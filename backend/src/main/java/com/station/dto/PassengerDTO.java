package com.station.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 乘客信息 DTO
 */
@Data
public class PassengerDTO {

    /**
     * 姓名
     */
    @NotBlank(message = "乘客姓名不能为空")
    private String name;

    /**
     * 身份证号
     */
    @NotBlank(message = "身份证号不能为空")
    @Pattern(regexp = "^\\d{17}[\\dXx]|\\d{15}$", message = "身份证号格式不正确")
    private String idCard;

    /**
     * 乘客类型 1-成人 2-儿童 3-学生 4-残疾军人
     */
    private Integer passengerType = 1;
}
