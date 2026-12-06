import request from './request'
import type { BookCopy } from '@/models/bookCopy'

//查询全部图书副本： GET /api/book-copy/list
export function listBookCopies(): Promise<BookCopy[]> {
  return request.get<BookCopy[]>('/book-copy/list')
}

//根据图书ID查询副本列表： GET /api/book-copy/book/{bookId}
export function listByBookId(bookId: number): Promise<BookCopy[]> {
  return request.get<BookCopy[]>(`/book-copy/book/${bookId}`)
}

// 新增图书副本：POST /api/book-copy
export function addBookCopy(data: Omit<BookCopy, 'id' | 'status'>): Promise<boolean> {
  return request.post<boolean>('/book-copy', data)
}

// 批量新增副本：POST /api/book-copy/add-batch
export function addBookCopiesBatch(data: { bookId: number; quantity: number }): Promise<boolean> {
  return request.post<boolean>('/book-copy/add-batch', data)
}

// 修改图书副本：PUT /api/book-copy
export function updateBookCopy(data: Partial<Omit<BookCopy, 'id'>> & Pick<BookCopy, 'id'>): Promise<boolean> {
  return request.put<boolean>('/book-copy', data)
}

//删除图书副本：DELETE /api/book-copy/{id}
export function deleteBookCopy(id: number): Promise<boolean> {
  return request.delete<boolean>(`/book-copy/${id}`)
}
