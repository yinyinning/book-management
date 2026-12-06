package com.teamdev.bookmanagement.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.teamdev.bookmanagement.common.Result;
import com.teamdev.bookmanagement.dto.request.AddBookCopiesBatchRequest;
import com.teamdev.bookmanagement.dto.request.AddBookCopyRequest;
import com.teamdev.bookmanagement.dto.request.UpdateBookCopyRequest;
import com.teamdev.bookmanagement.entity.BookCopy;
import com.teamdev.bookmanagement.service.BookCopyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/book-copy")
public class BookCopyController {
    private final BookCopyService bookCopyService;

    // 构造器注入,Spring 会自动把 BookCopyService 传进来
    public BookCopyController(BookCopyService bookCopyService) {
        this.bookCopyService = bookCopyService;
    }

    /** 按 id 查询单副本:GET /api/book-copy/1 */
    @GetMapping("/{id}")
    public Result<BookCopy> getById(@PathVariable Long id) {
        return Result.success(bookCopyService.getById(id));
    }

    /** 按图书 id 查询所有副本:GET /api/book-copy/book/{bookId} */
    @GetMapping("/book/{bookId}")
    public Result<List<BookCopy>> getByBookId(@PathVariable Long bookId) {
        return Result.success(bookCopyService.getByBookId(bookId));
    }

    /** 查询所有副本:GET /api/book-copy/list */
    @GetMapping("/list")
    public Result<List<BookCopy>> list() {
        return Result.success(bookCopyService.list());
    }

    /** 新增副本:POST /api/book-copy,body 传 JSON */
    @PostMapping
    @SaCheckRole("admin")
    public Result<Boolean> add(@Valid @RequestBody AddBookCopyRequest addBookCopyRequest) {
        return Result.success(bookCopyService.addBookCopy(addBookCopyRequest));
    }

    /** 批量新增副本:POST /api/book-copy/add-batch,body 传 {bookId, quantity} */
    @PostMapping("/add-batch")
    @SaCheckRole("admin")
    public Result<Boolean> addBatch(@Valid @RequestBody AddBookCopiesBatchRequest request) {
        return Result.success(bookCopyService.addBookCopiesBatch(request));
    }

    /** 修改副本:PUT /api/book-copy,body 传 JSON(必须带 id) */
    @PutMapping
    @SaCheckRole("admin")
    public Result<Boolean> update(@Valid @RequestBody UpdateBookCopyRequest updateBookCopyRequest) {
        return Result.success(bookCopyService.updateBookCopy(updateBookCopyRequest));
    }

    /** 删除副本:DELETE /api/book-copy/{id} */
    @DeleteMapping("/{id}")
    @SaCheckRole("admin")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(bookCopyService.deleteBookCopy(id));
    }
}
