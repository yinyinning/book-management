import request from './request'
import type { BorrowRecord } from '@/models/borrow'
import type { BookBorrowStat } from '@/models/stats'

// 借书：POST /api/borrow，body 传 {bookCopyId}
export function borrow(bookCopyId: number): Promise<string> {
  return request.post<string>('/borrow', { bookCopyId })
}

// 还书：PUT /api/borrow/return，body 传 {bookCopyId}
export function returnBook(bookCopyId: number): Promise<void> {
  return request.put<void>('/borrow/return', { bookCopyId })
}

// 管理员帮还：PUT /api/borrow/help/return，body 传 {bookCopyId}
export function helpReturn(bookCopyId: number): Promise<void> {
  return request.put<void>('/borrow/help/return', { bookCopyId })
}

// 查询我的借阅记录：GET /api/borrow/my
export function listMyRecord(): Promise<BorrowRecord[]> {
  return request.get<BorrowRecord[]>('/borrow/my')
}

// 查询我的借阅中的图书ID列表： GET /api/borrow/my/bookIds
export function listMyBookId(): Promise<number[]> {
  return request.get<number[]>('/borrow/my/bookIds')
}

//查询我借阅中的副本数量： GET /api/borrow/my/borrowing/count
export function countMyBorrowing(): Promise<number> {
  return request.get<number>('/borrow/my/borrowing/count')
}

// 管理员查询某用户借阅记录：GET /api/borrow/{id}
export function listUserRecord(id: number): Promise<BorrowRecord[]> {
  return request.get<BorrowRecord[]>(`/borrow/${id}`)
}

// 管理员查询所有借阅记录：GET /api/borrow/all
export function listAllRecord(): Promise<BorrowRecord[]> {
  return request.get<BorrowRecord[]>('/borrow/all')
}

// 管理员获取图书借阅次数统计：GET /api/borrow/stats
export function getBookBorrowStats(): Promise<BookBorrowStat[]> {
  return request.get<BookBorrowStat[]>('/borrow/stats')
}
