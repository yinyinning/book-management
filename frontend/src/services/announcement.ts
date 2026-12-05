import request from './request'
import type { Announcement } from '@/models/announcement'

// 查通告列表：GET /api/announcement/list?type=0
export function listAnnouncements(type: number): Promise<Announcement[]> {
  return request.get<Announcement[]>('/announcement/list', { params: { type } })
}

// 发布公告/申诉：POST /api/announcement/add，body 传 {title, content, type}
export function addAnnouncement(data: { title: string; content: string; type: number }): Promise<boolean> {
  return request.post<boolean>('/announcement/add', data)
}

// 删除通告：DELETE /api/announcement/delete/{id}
export function deleteAnnouncement(id: number): Promise<boolean> {
  return request.delete<boolean>(`/announcement/delete/${id}`)
}
