import { describe, it, expect } from 'vitest'
import { formatFileSize, formatNumber, formatJson, formatDateTime, formatDate } from '@/utils/formatters'

describe('formatFileSize', () => {
  it('处理空值与非法值', () => {
    expect(formatFileSize(undefined)).toBe('-')
    expect(formatFileSize(-1)).toBe('-')
  })
  it('0 字节', () => {
    expect(formatFileSize(0)).toBe('0 B')
  })
  it('按单位换算', () => {
    expect(formatFileSize(512)).toBe('512 B')
    expect(formatFileSize(1024)).toBe('1 KB')
    expect(formatFileSize(1024 * 1024)).toBe('1 MB')
    expect(formatFileSize(1536)).toBe('1.5 KB')
  })
})

describe('formatNumber', () => {
  it('空值返回 -', () => {
    expect(formatNumber(undefined)).toBe('-')
  })
  it('万级用万表示', () => {
    expect(formatNumber(12345)).toBe('1.2万')
  })
  it('千级用千分位', () => {
    expect(formatNumber(1234)).toBe('1,234')
  })
})

describe('formatJson', () => {
  it('空字符串返回空', () => {
    expect(formatJson(undefined)).toBe('')
    expect(formatJson('')).toBe('')
  })
  it('合法 JSON 缩进格式化', () => {
    expect(formatJson('{"a":1}')).toBe('{\n  "a": 1\n}')
  })
  it('非法 JSON 原样返回', () => {
    expect(formatJson('not json')).toBe('not json')
  })
})

describe('formatDateTime / formatDate', () => {
  it('空值返回 -', () => {
    expect(formatDateTime(undefined)).toBe('-')
    expect(formatDate(undefined)).toBe('-')
  })
  it('非法日期返回 -', () => {
    expect(formatDateTime('not-a-date')).toBe('-')
  })
  it('格式化具体日期', () => {
    const d = new Date(2025, 0, 5, 9, 8, 7) // 本地时间 2025-01-05 09:08:07
    expect(formatDate(d)).toBe('2025-01-05')
    expect(formatDateTime(d)).toBe('2025-01-05 09:08:07')
  })
})
