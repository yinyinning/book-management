package com.teamdev.bookmanagement.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.teamdev.bookmanagement.common.Result;
import com.teamdev.bookmanagement.dto.request.AddBookRequest;
import com.teamdev.bookmanagement.dto.request.AddBookWithCopiesRequest;
import com.teamdev.bookmanagement.dto.request.UpdateBookRequest;
import com.teamdev.bookmanagement.dto.response.BookResponse;
import com.teamdev.bookmanagement.dto.response.PageResponse;
import com.teamdev.bookmanagement.service.BookService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/book")
public class BookController {
    private final BookService bookService;

    // 构造器注入,Spring 会自动把 BookService 传进来
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /** 按 id 查询单本书:GET /api/book/{id} */
    @GetMapping("/{id}")
    public Result<BookResponse> getById(@PathVariable Long id) {
        return Result.success(bookService.getBookById(id));
    }

    /** 查询所有书:GET /api/book/list */
    @GetMapping("/list")
    public Result<List<BookResponse>> list() {
        return Result.success(bookService.listBooks());
    }

    /** 查询最热图书:GET /api/book/hot/{limit} */
    @GetMapping("/hot/{limit}")
    public Result<List<BookResponse>> listHotBooks(@PathVariable Integer limit){
        return Result.success(bookService.listHotBooks(limit));
    }

    /** 查询最新图书:GET /api/book/latest/{limit} */
    @GetMapping("/latest/{limit}")
    public Result<List<BookResponse>> listLatestBooks(@PathVariable Integer limit){
        return Result.success(bookService.listLatestBooks(limit));
    }

    /** 模糊分页查书:GET /api/book/search */
    @GetMapping("/search")
    public Result<PageResponse<BookResponse>> search(@RequestParam String keyword,@RequestParam(defaultValue = "1") Integer pageNum,@RequestParam(defaultValue = "10") Integer pageSize){
        return Result.success(bookService.search(keyword,pageNum,pageSize));
    }

    /** 新增书:POST /api/book,body 传 JSON */
    @PostMapping
    @SaCheckRole("admin")
    public Result<Long> add(@Valid @RequestBody AddBookRequest addBookRequest) {
        return Result.success(bookService.addBook(addBookRequest));
    }

    /** 新增图书并批量创建副本:POST /api/book/add-with-copies */
    @PostMapping("/add-with-copies")
    @SaCheckRole("admin")
    public Result<Long> addWithCopies(@Valid @RequestBody AddBookWithCopiesRequest request) {
        return Result.success(bookService.addBookWithCopies(request));
    }

    /** 修改书:PUT /api/book,body 传 JSON(必须带 id) */
    @PutMapping
    @SaCheckRole("admin")
    public Result<Boolean> update(@Valid @RequestBody UpdateBookRequest updateBookRequest) {
        return Result.success(bookService.updateBook(updateBookRequest));
    }

    /** 删除书:DELETE /api/book/{id} */
    @DeleteMapping("/{id}")
    @SaCheckRole("admin")
    public Result<Boolean> delete(@PathVariable Long id) {
        return Result.success(bookService.deleteBook(id));
    }
}

