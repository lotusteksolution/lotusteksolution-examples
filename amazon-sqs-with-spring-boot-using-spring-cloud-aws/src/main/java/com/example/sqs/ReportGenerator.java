package com.example.sqs;

public interface ReportGenerator {

    void generate(ReportJob job) throws Exception;
}
