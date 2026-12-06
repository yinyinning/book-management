package com.teamdev.bookmanagement.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.teamdev.bookmanagement.common.BusinessException;
import com.teamdev.bookmanagement.dto.request.AddBookCopiesBatchRequest;
import com.teamdev.bookmanagement.dto.request.AddBookCopyRequest;
import com.teamdev.bookmanagement.dto.request.UpdateBookCopyRequest;
import com.teamdev.bookmanagement.entity.Book;
import com.teamdev.bookmanagement.entity.BookCopy;
import com.teamdev.bookmanagement.entity.BorrowRecord;
import com.teamdev.bookmanagement.mapper.BookCopyMapper;
import com.teamdev.bookmanagement.mapper.BorrowRecordMapper;
import com.teamdev.bookmanagement.service.BookCopyService;
import com.teamdev.bookmanagement.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BookCopyServiceImpl extends ServiceImpl<BookCopyMapper, BookCopy> implements BookCopyService {
    private final BookService bookService;
    private final BorrowRecordMapper borrowRecordMapper;

    @Override
    public Boolean addBookCopy(AddBookCopyRequest addBookCopyRequest){
        Book book=bookService.getOptById(addBookCopyRequest.getBookId()).orElseThrow(()->new BusinessException(404,"图书不存在"));
        if (lambdaQuery().eq(BookCopy::getBarcode,addBookCopyRequest.getBarcode()).exists()){
            throw new BusinessException(400,"馆藏编码已存在");
        }
        boolean success=save(BookCopy.builder().bookId(addBookCopyRequest.getBookId()).barcode(addBookCopyRequest.getBarcode()).status(0).build());
        log.info("管理员[{}]增加图书《{}》(ISBN:{})的副本(BARCODE:{}){}", StpUtil.getLoginIdAsLong(),book.getTitle(),book.getIsbn(),addBookCopyRequest.getBarcode(),success?"成功":"失败");
        return success;
    }

    @Override
    @Transactional
    public Boolean addBookCopiesBatch(AddBookCopiesBatchRequest request){
        Book book = bookService.getOptById(request.getBookId()).orElseThrow(()->new BusinessException(404,"图书不存在"));
        int quantity = request.getQuantity()==null ? 1 : request.getQuantity();
        String prefix = book.getIsbn() + "-";
        // 找该书已有条码的最大序号，新条码从其后继续
        int maxSeq = 0;
        for (BookCopy c : lambdaQuery().eq(BookCopy::getBookId, book.getId()).list()){
            String b = c.getBarcode();
            if (b != null && b.startsWith(prefix)){
                try {
                    maxSeq = Math.max(maxSeq, Integer.parseInt(b.substring(prefix.length())));
                } catch (NumberFormatException ignored) {}
            }
        }
        List<BookCopy> copies = new ArrayList<>();
        for (int i=1; i<=quantity; i++){
            copies.add(BookCopy.builder().bookId(book.getId()).barcode(prefix + String.format("%03d", maxSeq+i)).status(0).build());
        }
        List<String> barcodeList = copies.stream().map(BookCopy::getBarcode).toList();
        if (lambdaQuery().in(BookCopy::getBarcode, barcodeList).exists()){
            throw new BusinessException(400, "生成的馆藏编码与已有副本冲突");
        }
        boolean success = saveBatch(copies);
        log.info("管理员[{}]为图书《{}》(ISBN:{})批量新增{}个副本{}", StpUtil.getLoginIdAsLong(), book.getTitle(), book.getIsbn(), quantity, success?"成功":"失败");
        return success;
    }

    @Override
    public Boolean updateBookCopy(UpdateBookCopyRequest updateBookCopyRequest){
        BookCopy bookCopy=getOptById(updateBookCopyRequest.getId()).orElseThrow(()->new BusinessException(404,"副本不存在"));
        Book book=bookService.getOptById(bookCopy.getBookId()).orElseThrow(()->new BusinessException(404,"意料外的错误:原副本图书不存在"));
        if (!(updateBookCopyRequest.getBarcode()==null||updateBookCopyRequest.getBarcode().isBlank())&&lambdaQuery().eq(BookCopy::getBarcode,updateBookCopyRequest.getBarcode()).ne(BookCopy::getId,updateBookCopyRequest.getId()).exists()){
            throw new BusinessException(400,"barcode已被占用，更新失败");
        }
        if (updateBookCopyRequest.getBarcode()==null||updateBookCopyRequest.getBarcode().isBlank()){
            updateBookCopyRequest.setBarcode(bookCopy.getBarcode());
        }
        if (updateBookCopyRequest.getBookId()==null){
            updateBookCopyRequest.setBookId(bookCopy.getBookId());
        }
        if (updateBookCopyRequest.getStatus()==null){
            updateBookCopyRequest.setStatus(bookCopy.getStatus());
        }
        Book updateBook=bookService.getOptById(updateBookCopyRequest.getBookId()).orElseThrow(()->new BusinessException(404,"图书不存在"));
        boolean success=updateById(BookCopy.builder().id(updateBookCopyRequest.getId()).barcode(updateBookCopyRequest.getBarcode()).bookId(updateBookCopyRequest.getBookId()).status(updateBookCopyRequest.getStatus()).build());
        log.info("管理员[{}]更新副本id为[{}]的书《{}》(ISBN:{})的副本(BARCODE:{})更新为书《{}》(ISBN:{})的副本(BARCODE:{}){}",StpUtil.getLoginIdAsLong(),updateBookCopyRequest.getId(),book.getTitle(),book.getIsbn(),bookCopy.getBarcode(),updateBook.getTitle(),updateBook.getIsbn(),updateBookCopyRequest.getBarcode(),success?"成功":"失败");
        return success;
    }

    @Override
    public Boolean deleteBookCopy(Long id){
        BookCopy bookCopy=getOptById(id).orElseThrow(()->new BusinessException(404,"副本不存在"));
        Book book=bookService.getOptById(bookCopy.getBookId()).orElseThrow(()->new BusinessException(404,"意料外的错误:删除的副本图书不存在"));
        if (new LambdaQueryChainWrapper<>(borrowRecordMapper).eq(BorrowRecord::getBookCopyId,id).eq(BorrowRecord::getStatus,0).exists()){
            throw new BusinessException(400,"该副本有未归还的借阅记录,无法删除");
        }
        boolean success=removeById(id);
        log.info("管理员[{}]删除副本id为[{}]的书《{}》(ISBN:{})的副本(BARCODE:{}){}",StpUtil.getLoginIdAsLong(),id,book.getTitle(),book.getIsbn(),bookCopy.getBarcode(),success?"成功":"失败");
        return success;
    }

    @Override
    public List<BookCopy> getByBookId(Long bookId){
        return lambdaQuery().eq(BookCopy::getBookId,bookId).list();
    }
}
