import request from './request'
import type { Book, BookType, PageResult } from '@/models/book'

//按ID查询图书： GET /api/book/{id}
export function getById(id: number): Promise<Book> {
  return request.get<Book>(`/book/${id}`)
}

//查询全部图书： GET /api/book/list
export function listBooks(): Promise<Book[]> {
  return request.get<Book[]>('/book/list')
}

//查询最热图书： GET /api/book/hot/{limit}
export function listHotBooks(limit: number): Promise<Book[]> {
  return request.get<Book[]>(`/book/hot/${limit}`)
}

//查询最新图书： GET /api/book/latest/{limit}
export function listLatestBooks(limit: number): Promise<Book[]> {
  return request.get<Book[]>(`/book/latest/${limit}`)
}

// 分页模糊搜索：GET /api/book/search?keyword=&pageNum=&pageSize=
export function searchBooks(keyword: string, pageNum: number, pageSize: number): Promise<PageResult<Book>> {
  return request.get<PageResult<Book>>('/book/search', { params: { keyword, pageNum, pageSize } })
}

// 新增图书：POST /api/book
export function addBook(data: Omit<Book, 'id' | 'types'>): Promise<number> {
  return request.post<number>('/book', data)
}

// 新增图书并批量创建副本：POST /api/book/add-with-copies
export function addBookWithCopies(data: Omit<Book, 'id' | 'types'> & { quantity: number }): Promise<number> {
  return request.post<number>('/book/add-with-copies', data)
}

// 修改图书：PUT /api/book
export function updateBook(data: Omit<Book, 'types'>): Promise<boolean> {
  return request.put<boolean>('/book', data)
}

//删除图书：DELETE /api/book/{id}
export function deleteBook(id: number): Promise<boolean> {
  return request.delete<boolean>(`/book/${id}`)
}

//获取所有图书分类：GET /api/book-type/list
export function getAllTypes(): Promise<BookType[]> {
  return request.get<BookType[]>('/book-type/list')
}

//列出某分类下的所有图书：GET /api/book-type/{typeId}/books
export function getBooksByType(typeId: number): Promise<Book[]> {
  return request.get<Book[]>(`/book-type/${typeId}/books`)
}

//列出某图书的所有分类：GET /api/book/{bookId}/types
export function getTypesByBook(bookId: number): Promise<BookType[]> {
  return request.get<BookType[]>(`/book/${bookId}/types`)
}

//新增分类：POST /api/book-type/add
export function addBookType(name: string): Promise<boolean> {
  return request.post<boolean>('/book-type/add', { name })
}

//更改分类名：PUT /api/book-type/update
export function updateBookType(id: number, name: string): Promise<boolean> {
  return request.put<boolean>('/book-type/update', { id, name })
}

//删除分类：DELETE /api/book-type/delete/{id}
export function deleteBookType(id: number): Promise<boolean> {
  return request.delete<boolean>(`/book-type/delete/${id}`)
}

//为某本书额外增加分类：PUT /api/book/add/{bookId}/types
export function addBookTypes(bookId: number, typeIds: number[]): Promise<boolean> {
  return request.put<boolean>(`/book/add/${bookId}/types`, { typeIds })
}

//为某本书重新设置分类：PUT /api/book/reset/{bookId}/types
export function resetBookTypes(bookId: number, typeIds: number[]): Promise<boolean> {
  return request.put<boolean>(`/book/reset/${bookId}/types`, { typeIds })
}

//清空某本书的分类： DELETE /api/book/clear/{bookId}/types
export function clearBookTypes(bookId: number): Promise<boolean> {
  return request.delete<boolean>(`/book/clear/${bookId}/types`)
}
