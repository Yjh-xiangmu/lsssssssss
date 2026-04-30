package com.volunteer.volunteersystem.service;

public interface DataExportService {

    byte[] exportVolunteers();

    byte[] exportActivities();

    byte[] exportServiceRecords();

    byte[] exportExchangeRecords();
}
