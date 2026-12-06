package com.teamdev.bookmanagement.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddBookCopiesBatchRequest {
    /** 图书id */
    @NotNull(message = "图书id不能为空")
    private Long bookId;

    /** 副本数量 */
    @NotNull(message = "副本数量不能为空")
    @Min(value = 1, message = "副本数量至少为1")
    @Max(value = 100, message = "副本数量最多为100")
    private Integer quantity;
}
