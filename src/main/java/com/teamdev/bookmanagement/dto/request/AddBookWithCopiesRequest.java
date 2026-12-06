package com.teamdev.bookmanagement.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddBookWithCopiesRequest {
    /** ISBN号 */
    @NotBlank
    @Size(max=20)
    @Pattern(regexp = "^\\S+$",message = "ISBN号不能包含空白字符")
    private String isbn;

    /** 书名 */
    @NotBlank
    @Size(max = 100)
    @Pattern(regexp = "^\\S+$",message = "书名不能包含空白字符")
    private String title;

    /**作者*/
    @Size(max = 50)
    @Pattern(regexp = "^\\S+$",message = "作者名可以为空但不能包含空白字符")
    private String author;

    /** 出版社 */
    @Size(max = 100)
    @Pattern(regexp = "^\\S+$",message = "出版社可以为空但不能包含空白字符")
    private String publisher;

    /** 副本数量 */
    @NotNull(message = "副本数量不能为空")
    @Min(value = 1, message = "副本数量至少为1")
    @Max(value = 100, message = "副本数量最多为100")
    private Integer quantity;
}
