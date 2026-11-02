package com.anttu.dynamic.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 描述
 *
 * @ClassName：QueryPageBean
 * @Description：分页查询 bean
 * @author：Anttu
 * @Date：6/11/2021 00:29
 */
@Schema(description = "分页查询参数")
@Data
public class QueryPageBean {
    @Schema(description = "页码（从 1 开始）", example = "1")
    private int num;

    @Schema(description = "每页条数", example = "10")
    private int size;
}
