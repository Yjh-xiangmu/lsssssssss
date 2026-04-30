<template>
  <div class="dashboard">
    <div class="header">
      <h1>社区志愿者管理系统 · 数据大屏</h1>
      <span class="time">{{ currentTime }}</span>
    </div>

    <div class="panel">
      <div class="panel-title">志愿者增长趋势</div>
      <div ref="chartVolunteerTrend" class="chart-container"></div>
    </div>

    <div class="panel">
      <div class="panel-title">系统总览</div>
      <div class="overview-cards">
        <div class="stat-card"><span class="value">{{ overview.volunteerCount || 0 }}</span><span class="label">志愿者总数</span></div>
        <div class="stat-card"><span class="value">{{ overview.activityCount || 0 }}</span><span class="label">活动总数</span></div>
        <div class="stat-card"><span class="value">{{ overview.totalHours || 0 }}</span><span class="label">累计服务时长(h)</span></div>
        <div class="stat-card"><span class="value">{{ overview.totalPoints || 0 }}</span><span class="label">累计发放积分</span></div>
      </div>
    </div>

    <div class="panel">
      <div class="panel-title">活动类型分布</div>
      <div ref="chartActivityType" class="chart-container"></div>
    </div>

    <div class="panel">
      <div class="panel-title">服务时长排行榜 Top10</div>
      <div ref="chartHoursRank" class="chart-container"></div>
    </div>

    <div class="panel">
      <div class="panel-title">活动状态统计</div>
      <div ref="chartActivityStatus" class="chart-container"></div>
    </div>

    <div class="panel">
      <div class="panel-title">勋章获得统计</div>
      <div ref="chartBadgeStats" class="chart-container"></div>
    </div>

    <div class="panel">
      <div class="panel-title">社区志愿服务分布</div>
      <div ref="chartCommunity" class="chart-container"></div>
    </div>

    <div class="panel">
      <div class="panel-title">积分兑换趋势</div>
      <div ref="chartPointsTrend" class="chart-container"></div>
    </div>

    <div class="panel">
      <div class="panel-title">证书发放统计</div>
      <div ref="chartCertStats" class="chart-container"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import {
  getOverview,
  getVolunteerTrend,
  getActivityTypeDistribution,
  getHoursRanking,
  getActivityStatus,
  getBadgeStatistics,
  getCommunityDistribution,
  getPointsTrend
} from '@/api/statistics'

const currentTime = ref('')
const overview = ref({})

const chartVolunteerTrend = ref(null)
const chartActivityType = ref(null)
const chartHoursRank = ref(null)
const chartActivityStatus = ref(null)
const chartBadgeStats = ref(null)
const chartCommunity = ref(null)
const chartPointsTrend = ref(null)
const chartCertStats = ref(null)

const chartInstances = []

const lightTheme = {
  textStyle: { color: '#475569' },
  legend: { textStyle: { color: '#475569' } },
  grid: { left: '12%', right: '8%', top: '15%', bottom: '15%' }
}

function initChart(el) {
  const instance = echarts.init(el)
  chartInstances.push(instance)
  return instance
}

let timeTimer = null

function updateTime() {
  currentTime.value = new Date().toLocaleString('zh-CN')
}

async function loadOverview() {
  try {
    const res = await getOverview()
    overview.value = res.data || {}
  } catch { /* handled */ }
}

async function loadVolunteerTrend() {
  try {
    const res = await getVolunteerTrend()
    const d = res.data
    if (!d) return
    const chart = initChart(chartVolunteerTrend.value)
    chart.setOption({
      ...lightTheme,
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: d.months, axisLine: { lineStyle: { color: '#cbd5e1' } }, axisLabel: { color: '#64748b', fontSize: 10 } },
      yAxis: { type: 'value', axisLine: { lineStyle: { color: '#cbd5e1' } }, splitLine: { lineStyle: { color: '#f1f5f9' } }, axisLabel: { color: '#64748b' } },
      series: [{
        type: 'line', data: d.counts, smooth: true,
        lineStyle: { color: '#3b82f6', width: 2 },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(59,130,246,0.25)' }, { offset: 1, color: 'rgba(59,130,246,0)' }]) },
        itemStyle: { color: '#3b82f6' }
      }]
    })
  } catch { /* handled */ }
}

async function loadActivityTypeDistribution() {
  try {
    const res = await getActivityTypeDistribution()
    const d = res.data
    if (!d) return
    const chart = initChart(chartActivityType.value)
    const pieData = (d.types || []).map((t, i) => ({ name: t, value: d.counts[i] }))
    chart.setOption({
      ...lightTheme,
      tooltip: { trigger: 'item' },
      legend: { orient: 'horizontal', top: 0, left: 'center', textStyle: { color: '#475569', fontSize: 11 }, itemWidth: 12, itemHeight: 12, itemGap: 10 },
      series: [{
        type: 'pie', radius: ['35%', '65%'], center: ['50%', '60%'],
        data: pieData,
        label: { show: false },
        labelLine: { show: false },
        itemStyle: { borderColor: '#fff', borderWidth: 2 },
        color: ['#3b82f6', '#60a5fa', '#93c5fd', '#1d4ed8', '#2563eb', '#7dd3fc', '#38bdf8', '#0ea5e9']
      }]
    })
  } catch { /* handled */ }
}

async function loadHoursRanking() {
  try {
    const res = await getHoursRanking()
    const d = res.data
    if (!d) return
    const chart = initChart(chartHoursRank.value)
    chart.setOption({
      ...lightTheme,
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: d.names, axisLine: { lineStyle: { color: '#cbd5e1' } }, axisLabel: { color: '#64748b', fontSize: 10 } },
      yAxis: { type: 'value', name: '小时', nameTextStyle: { color: '#64748b' }, axisLine: { lineStyle: { color: '#cbd5e1' } }, splitLine: { lineStyle: { color: '#f1f5f9' } }, axisLabel: { color: '#64748b' } },
      series: [{
        type: 'bar', data: d.hours,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#3b82f6' }, { offset: 1, color: '#93c5fd' }]),
          borderRadius: [4, 4, 0, 0]
        },
        barWidth: '50%'
      }]
    })
  } catch { /* handled */ }
}

async function loadActivityStatus() {
  try {
    const res = await getActivityStatus()
    const d = res.data
    if (!d) return
    const chart = initChart(chartActivityStatus.value)
    const pieData = (d.statusNames || []).map((n, i) => ({ name: n, value: d.statusCounts[i] }))
    chart.setOption({
      ...lightTheme,
      tooltip: { trigger: 'item' },
      legend: { orient: 'horizontal', top: 0, left: 'center', textStyle: { color: '#475569', fontSize: 11 }, itemWidth: 12, itemHeight: 12, itemGap: 10 },
      series: [{
        type: 'pie', radius: ['40%', '70%'], center: ['50%', '60%'],
        data: pieData,
        label: { show: false },
        labelLine: { show: false },
        itemStyle: { borderColor: '#fff', borderWidth: 2 },
        color: ['#94a3b8', '#3b82f6', '#2563eb', '#60a5fa', '#93c5fd']
      }]
    })
  } catch { /* handled */ }
}

async function loadBadgeStatistics() {
  try {
    const res = await getBadgeStatistics()
    const d = res.data
    if (!d) return
    const chart = initChart(chartBadgeStats.value)
    const names = (d.badgeNames || []).map((n, i) => (d.badgeIcons || [])[i] + ' ' + n)
    chart.setOption({
      ...lightTheme,
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: names, axisLine: { lineStyle: { color: '#cbd5e1' } }, axisLabel: { color: '#64748b', fontSize: 10 } },
      yAxis: { type: 'value', name: '人数', nameTextStyle: { color: '#64748b' }, axisLine: { lineStyle: { color: '#cbd5e1' } }, splitLine: { lineStyle: { color: '#f1f5f9' } }, axisLabel: { color: '#64748b' } },
      series: [{
        type: 'bar', data: d.earnCounts,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#1d4ed8' }, { offset: 1, color: '#60a5fa' }]),
          borderRadius: [4, 4, 0, 0]
        },
        barWidth: '45%'
      }]
    })
  } catch { /* handled */ }
}

async function loadCommunityDistribution() {
  try {
    const res = await getCommunityDistribution()
    const d = res.data
    if (!d) return
    const chart = initChart(chartCommunity.value)
    chart.setOption({
      ...lightTheme,
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: d.communities, axisLine: { lineStyle: { color: '#cbd5e1' } }, axisLabel: { color: '#64748b', fontSize: 10 } },
      yAxis: { type: 'value', name: '人数', nameTextStyle: { color: '#64748b' }, axisLine: { lineStyle: { color: '#cbd5e1' } }, splitLine: { lineStyle: { color: '#f1f5f9' } }, axisLabel: { color: '#64748b' } },
      series: [{
        type: 'bar', data: d.counts,
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: '#2563eb' }, { offset: 1, color: '#93c5fd' }]),
          borderRadius: [4, 4, 0, 0]
        },
        barWidth: '45%'
      }]
    })
  } catch { /* handled */ }
}

async function loadPointsTrend() {
  try {
    const res = await getPointsTrend()
    const d = res.data
    if (!d) return
    const chart = initChart(chartPointsTrend.value)
    chart.setOption({
      ...lightTheme,
      tooltip: { trigger: 'axis' },
      xAxis: { type: 'category', data: d.months, axisLine: { lineStyle: { color: '#cbd5e1' } }, axisLabel: { color: '#64748b', fontSize: 10 } },
      yAxis: { type: 'value', name: '积分', nameTextStyle: { color: '#64748b' }, axisLine: { lineStyle: { color: '#cbd5e1' } }, splitLine: { lineStyle: { color: '#f1f5f9' } }, axisLabel: { color: '#64748b' } },
      series: [{
        type: 'line', data: d.points, smooth: true,
        lineStyle: { color: '#1d4ed8', width: 2 },
        areaStyle: { color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [{ offset: 0, color: 'rgba(29,78,216,0.2)' }, { offset: 1, color: 'rgba(29,78,216,0)' }]) },
        itemStyle: { color: '#1d4ed8' }
      }]
    })
  } catch { /* handled */ }
}

async function loadCertStats() {
  try {
    const res = await getOverview()
    const d = res.data
    if (!d) return
    const chart = initChart(chartCertStats.value)
    chart.setOption({
      ...lightTheme,
      tooltip: { trigger: 'item' },
      legend: { orient: 'horizontal', top: 0, left: 'center', textStyle: { color: '#475569', fontSize: 11 }, itemWidth: 12, itemHeight: 12, itemGap: 10 },
      series: [{
        type: 'pie', radius: ['40%', '70%'], center: ['50%', '60%'],
        data: [
          { name: '志愿者总数', value: d.volunteerCount || 0 },
          { name: '活动总数', value: d.activityCount || 0 }
        ],
        label: { show: false },
        labelLine: { show: false },
        itemStyle: { borderColor: '#fff', borderWidth: 2 },
        color: ['#3b82f6', '#93c5fd']
      }]
    })
  } catch { /* handled */ }
}

function handleResize() {
  chartInstances.forEach(c => c.resize())
}

onMounted(() => {
  updateTime()
  timeTimer = setInterval(updateTime, 1000)

  loadOverview()
  loadVolunteerTrend()
  loadActivityTypeDistribution()
  loadHoursRanking()
  loadActivityStatus()
  loadBadgeStatistics()
  loadCommunityDistribution()
  loadPointsTrend()
  loadCertStats()

  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  if (timeTimer) clearInterval(timeTimer)
  window.removeEventListener('resize', handleResize)
  chartInstances.forEach(c => c.dispose())
})
</script>

<style scoped>
.dashboard {
  display: grid;
  grid-template-columns: 1fr 1.2fr 1fr;
  grid-template-rows: 60px 1fr 1fr 1fr;
  gap: 10px;
  padding: 10px;
  height: 100vh;
  background: #f0f4ff;
  color: #1e293b;
  font-family: 'Microsoft YaHei', sans-serif;
  overflow: hidden;
}
.header {
  grid-column: 1 / -1;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  background: white;
  border: 1px solid #dbeafe;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(59,130,246,0.08);
}
.header h1 {
  font-size: 24px;
  font-weight: 700;
  color: #1e40af;
  letter-spacing: 4px;
}
.header .time {
  position: absolute;
  right: 24px;
  font-size: 13px;
  color: #64748b;
}
.panel {
  background: white;
  border: 1px solid #e2e8f0;
  border-radius: 10px;
  padding: 14px;
  position: relative;
  box-shadow: 0 1px 4px rgba(0,0,0,0.04);
}
.panel-title {
  font-size: 13px;
  font-weight: 600;
  color: #3b82f6;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.panel-title::before {
  content: '';
  width: 3px;
  height: 14px;
  background: #3b82f6;
  border-radius: 2px;
}
.chart-container {
  width: 100%;
  height: calc(100% - 32px);
}
.overview-cards {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  height: calc(100% - 32px);
}
.stat-card {
  background: #f8faff;
  border: 1px solid #e2e8f0;
  border-radius: 8px;
  padding: 14px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.stat-card .value {
  font-size: 28px;
  font-weight: 700;
  color: #2563eb;
}
.stat-card .label {
  font-size: 11px;
  color: #64748b;
  margin-top: 4px;
}
</style>
