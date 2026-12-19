import request from '@/utils/request'

export function getBorrowRecords(params) {
  return request.get('/borrow-records', { params })
}

export function borrowBook(data) {
  return request.post('/borrow-records', data)
}

export function returnBook(id) {
  return request.post(`/borrow-records/${id}/return`)
}
