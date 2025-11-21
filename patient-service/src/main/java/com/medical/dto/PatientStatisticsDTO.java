package com.medical.dto;

import com.medical.enums.BloodType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatientStatisticsDTO {
    
    private long totalPatients;
    private long activePatients;
    private long inactivePatients;
    private Long newThisMonth;
    private Long newThisWeek;
    private Double growthRate;
    private Integer averageAge;
    private Long maleCount;
    private Long femaleCount;
}