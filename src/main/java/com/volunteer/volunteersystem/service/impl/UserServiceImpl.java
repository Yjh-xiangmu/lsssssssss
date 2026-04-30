package com.volunteer.volunteersystem.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.volunteer.volunteersystem.Entity.User;
import com.volunteer.volunteersystem.common.convention.exception.ServiceException;
import com.volunteer.volunteersystem.domain.dto.EmailLoginRequest;
import com.volunteer.volunteersystem.domain.dto.ForgotPasswordRequest;
import com.volunteer.volunteersystem.domain.dto.LoginRequest;
import com.volunteer.volunteersystem.domain.dto.RegisterRequest;
import com.volunteer.volunteersystem.domain.vo.LoginRequestVO;
import com.volunteer.volunteersystem.mapper.UserMapper;
import com.volunteer.volunteersystem.service.EmailService;
import com.volunteer.volunteersystem.service.UserService;
import com.volunteer.volunteersystem.utils.JwtUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private EmailService emailService;

    // BCrypt 密码加密器
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // 从配置文件读取文件大小限制
    @Value("${spring.servlet.multipart.max-file-size:2MB}")
    private String maxFileSize;

    // 允许上传的图片类型
    private static final List<String> ALLOWED_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif");

    @Override
    public LoginRequestVO login(LoginRequest requestParam) {
        verifyCaptcha(requestParam.getCaptchaKey(), requestParam.getCaptchaCode());

        LambdaQueryWrapper<User> queryWrapper = Wrappers.lambdaQuery(User.class)
                .eq(User::getUsername, requestParam.getUsername())
                .eq(User::getUserType, requestParam.getUserType())
                .eq(User::getStatus, 1);
        User userDO = userMapper.selectOne(queryWrapper);
        if (userDO == null) {
            throw new ServiceException("用户名、密码或角色类型不匹配");
        }

        // 使用 BCrypt 校验密码（兼容明文旧密码过渡）
        if (!passwordEncoder.matches(requestParam.getPassword(), userDO.getPassword())) {
            // 兼容旧明文密码：如果 BCrypt 校验失败，尝试明文比对
            if (!requestParam.getPassword().equals(userDO.getPassword())) {
                throw new ServiceException("用户名、密码或角色类型不匹配");
            }
            // 旧明文密码匹配成功，自动升级为 BCrypt 加密存储
            userDO.setPassword(passwordEncoder.encode(userDO.getPassword()));
            userMapper.updateById(userDO);
        }

        // 构建返回对象
        LoginRequestVO result = new LoginRequestVO();
        BeanUtils.copyProperties(userDO, result);

        // 检查是否存在token
        String loginKey = "login:" + userDO.getId();
        Map<Object, Object> hasLoginMap = redisTemplate.opsForHash().entries(loginKey);
        if (hasLoginMap != null && !hasLoginMap.isEmpty()) {
            // Token exists: renew TTL and return existing token
            redisTemplate.expire(loginKey, 12, TimeUnit.HOURS);
            String existingToken = hasLoginMap.keySet().stream()
                    .findFirst()
                    .map(Object::toString)
                    .orElse(null);
            if (existingToken != null) {
                result.setToken(existingToken);
                return result;
            }
        }

        // 保存token到redis
        String token = jwtUtil.generateToken(userDO.getId(), userDO.getUserType());
        result.setToken(token);
        redisTemplate.opsForHash().put(loginKey, token, com.alibaba.fastjson2.JSON.toJSONString(result));
        redisTemplate.expire(loginKey, 12, TimeUnit.HOURS);

        return result;
    }

    @Override
    public String register(RegisterRequest request, MultipartFile avatar) {
        String phoneRegex = "^1[3-9]\\d{9}$";
        if (request.getPhone() == null || !request.getPhone().matches(phoneRegex)) {
            throw new RuntimeException("手机号格式不正确");
        }

        String emailRegex = "^[a-zA-Z0-9._%+-]+@(163\\.com|qq\\.com|gmail\\.com|outlook\\.com|hotmail\\.com|126\\.com|sina\\.com|foxmail\\.com|yeah\\.net|139\\.com|189\\.cn|sohu\\.com|aliyun\\.com|icloud\\.com|mail\\.com|yahoo\\.com|protonmail\\.com)$";
        if (request.getEmail() == null || !request.getEmail().matches(emailRegex)) {
            throw new RuntimeException("邮箱格式不正确，请使用常见邮箱如@163.com、@qq.com等");
        }

        String idCardRegex = "^[1-9]\\d{5}(18|19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[\\dX]$";
        if (request.getIdCard() == null || !request.getIdCard().matches(idCardRegex)) {
            throw new RuntimeException("身份证号格式不正确");
        }

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, request.getUsername());
        Long count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("用户名已存在");
        }

        queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, request.getPhone());
        count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("手机号已被注册");
        }

        queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, request.getEmail());
        count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("邮箱已被注册");
        }

        queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getIdCard, request.getIdCard());
        count = userMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new RuntimeException("身份证号已被注册");
        }

        User user = User
                .builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .realName(request.getRealName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .idCard(request.getIdCard())
                .community(request.getCommunity())
                .skills(request.getSkills())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        int type = (request.getUserType() != null) ? request.getUserType() : 1;
        user.setUserType(type);
        if (type == 2) {
            user.setStatus(2);
        } else {
            user.setStatus(1);
        }

        user.setStarLevel(1);
        user.setTotalHours(new java.math.BigDecimal(0));
        user.setTotalPoints(0);

        int result = userMapper.insert(user);
        if (result > 0) {
            if (avatar != null && !avatar.isEmpty()) {
                try {
                    String avatarPath = saveAvatarFile(user.getId(), avatar);
                    user.setAvatar(avatarPath);
                    userMapper.updateById(user);
                } catch (Exception e) {
                }
            }
            return "注册成功";
        } else {
            throw new RuntimeException("注册失败");
        }
    }

    private String saveAvatarFile(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        long maxSizeBytes = parseMaxFileSize(maxFileSize);
        if (file.getSize() > maxSizeBytes) {
            throw new RuntimeException("头像文件大小不能超过" + maxFileSize);
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new RuntimeException("文件名无效");
        }
        String ext = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_TYPES.contains(ext)) {
            throw new RuntimeException("仅支持jpg/jpeg/png/gif格式的图片");
        }

        String newFilename = userId + "_" + System.currentTimeMillis() + "." + ext;
        String avatarDir = getAvatarStoragePath();
        File dir = new File(avatarDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File dest = new File(dir, newFilename);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new RuntimeException("头像保存失败：" + e.getMessage());
        }

        return "/images/avatar/" + newFilename;
    }

    @Override
    public boolean updateUserInfo(Long userId, String realName, String phone, String email, String address, String skills) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 检查手机号是否被其他用户使用
        if (phone != null && !phone.equals(user.getPhone())) {
            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getPhone, phone)
                    .ne(User::getId, userId);
            Long count = userMapper.selectCount(queryWrapper);
            if (count > 0) {
                throw new RuntimeException("手机号已被使用");
            }
        }

        user.setRealName(realName);
        user.setPhone(phone);
        user.setEmail(email);
        user.setAddress(address);
        user.setSkills(skills);

        return userMapper.updateById(user) > 0;
    }

    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 使用 BCrypt 校验旧密码（兼容明文旧密码过渡）
        boolean oldPasswordMatched = passwordEncoder.matches(oldPassword, user.getPassword());
        if (!oldPasswordMatched && !oldPassword.equals(user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }

        // 使用 BCrypt 加密新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        return userMapper.updateById(user) > 0;
    }

    @Override
    public User getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            // 脱敏：清除密码字段
            user.setPassword(null);
        }
        return user;
    }

    @Override
    public String uploadAvatar(Long userId, MultipartFile file) {
        // 校验用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 校验文件是否为空
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("请选择要上传的头像文件");
        }

        // 校验文件大小
        long maxSizeBytes = parseMaxFileSize(maxFileSize);
        if (file.getSize() > maxSizeBytes) {
            throw new RuntimeException("头像文件大小不能超过" + maxFileSize);
        }

        // 校验文件类型
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new RuntimeException("文件名无效");
        }
        String ext = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
        if (!ALLOWED_TYPES.contains(ext)) {
            throw new RuntimeException("仅支持jpg/jpeg/png/gif格式的图片");
        }

        // 生成唯一文件名
        String newFilename = userId + "_" + System.currentTimeMillis() + "." + ext;

        // 确保头像目录存在
        String avatarDir = getAvatarStoragePath();
        File dir = new File(avatarDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // 保存文件
        File dest = new File(dir, newFilename);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            throw new RuntimeException("头像保存失败：" + e.getMessage());
        }

        // 更新数据库中的头像路径
        String avatarPath = "/images/avatar/" + newFilename;
        user.setAvatar(avatarPath);
        userMapper.updateById(user);

        return avatarPath;
    }

    /**
     * 解析配置文件中的文件大小限制（如 "2MB" -> 字节数）
     */
    private long parseMaxFileSize(String maxSizeStr) {
        maxSizeStr = maxSizeStr.trim().toUpperCase();
        if (maxSizeStr.endsWith("MB")) {
            return Long.parseLong(maxSizeStr.replace("MB", "")) * 1024 * 1024;
        } else if (maxSizeStr.endsWith("KB")) {
            return Long.parseLong(maxSizeStr.replace("KB", "")) * 1024;
        } else {
            return Long.parseLong(maxSizeStr);
        }
    }

    /**
     * 获取头像文件存储路径（基于项目运行目录下的static/images/avatar）
     */
    private String getAvatarStoragePath() {
        // 优先使用项目根目录下的 static/images/avatar，确保文件持久化
        String projectPath = System.getProperty("user.dir");
        return projectPath + File.separator + "src" + File.separator + "main"
                + File.separator + "resources" + File.separator + "static"
                + File.separator + "images" + File.separator + "avatar";
    }

    @Override
    public LoginRequestVO loginByEmail(EmailLoginRequest request) {
        verifyCaptcha(request.getCaptchaKey(), request.getCaptchaCode());

        if (!emailService.verifyEmailCode(request.getEmail(), request.getCode())) {
            throw new ServiceException("邮箱验证码错误或已过期");
        }

        LambdaQueryWrapper<User> queryWrapper = Wrappers.lambdaQuery(User.class)
                .eq(User::getEmail, request.getEmail())
                .eq(User::getUserType, request.getUserType())
                .eq(User::getStatus, 1);
        User userDO = userMapper.selectOne(queryWrapper);
        if (userDO == null) {
            throw new ServiceException("邮箱未注册或用户类型不匹配");
        }

        LoginRequestVO result = new LoginRequestVO();
        BeanUtils.copyProperties(userDO, result);

        // 检查并存储Redis key
        String loginKey = "login:" + userDO.getId();
        Map<Object, Object> hasLoginMap = redisTemplate.opsForHash().entries(loginKey);
        if (hasLoginMap != null && !hasLoginMap.isEmpty()) {
            redisTemplate.expire(loginKey, 12, TimeUnit.HOURS);
            String existingToken = hasLoginMap.keySet().stream()
                    .findFirst()
                    .map(Object::toString)
                    .orElse(null);
            if (existingToken != null) {
                result.setToken(existingToken);
                return result;
            }
        }

        String token = jwtUtil.generateToken(userDO.getId(), userDO.getUserType());
        result.setToken(token);

        redisTemplate.opsForHash().put(loginKey, token, com.alibaba.fastjson2.JSON.toJSONString(result));
        redisTemplate.expire(loginKey, 12, TimeUnit.HOURS);

        return result;
    }

    @Override
    public void logout(Long userId) {
        redisTemplate.delete("login:" + userId);
    }

    @Override
    public String resetPassword(ForgotPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("两次输入的密码不一致");
        }

        if (!emailService.verifyEmailCode(request.getEmail(), request.getCode())) {
            throw new RuntimeException("邮箱验证码错误或已过期");
        }

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, request.getEmail());
        User user = userMapper.selectOne(queryWrapper);
        if (user == null) {
            throw new RuntimeException("该邮箱未注册");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userMapper.updateById(user);
        return "密码重置成功";
    }

    private void verifyCaptcha(String captchaKey, String captchaCode) {
        if (captchaKey == null || captchaKey.trim().isEmpty()
                || captchaCode == null || captchaCode.trim().isEmpty()) {
            throw new ServiceException("请输入图形验证码");
        }

        Object stored = redisTemplate.opsForValue().get("captcha:" + captchaKey);
        if (stored == null) {
            throw new ServiceException("图形验证码已过期，请刷新");
        }

        if (!stored.toString().equalsIgnoreCase(captchaCode)) {
            throw new ServiceException("图形验证码错误");
        }

        redisTemplate.delete("captcha:" + captchaKey);
    }
}
