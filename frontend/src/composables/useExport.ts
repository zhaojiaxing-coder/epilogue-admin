/**
 * 数据导出 composable — Excel + PDF
 */
import * as XLSX from 'xlsx'
import jsPDF from 'jspdf'
import 'jspdf-autotable'

interface ExportColumn<T extends Record<string, unknown> = Record<string, unknown>> {
  prop: keyof T & string
  label: string
}

type AutoTableDoc = jsPDF & {
  autoTable: (options: Record<string, unknown>) => void
}

/**
 * 导出 Excel
 * @param {Array} rows - 数据行数组
 * @param {Array} columns - 列定义 [{ prop, label }]
 * @param {string} filename - 文件名（不含扩展名）
 */
export function exportExcel<T extends Record<string, unknown>>(rows: T[], columns: ExportColumn<T>[], filename = 'export') {
  const data = rows.map(row => {
    const obj: Record<string, unknown> = {}
    columns.forEach(col => {
      obj[col.label] = row[col.prop] ?? ''
    })
    return obj
  })

  const ws = XLSX.utils.json_to_sheet(data)
  const wb = XLSX.utils.book_new()
  XLSX.utils.book_append_sheet(wb, ws, 'Sheet1')
  XLSX.writeFile(wb, `${filename}.xlsx`)
}

/**
 * 导出 PDF
 * @param {Array} rows - 数据行数组
 * @param {Array} columns - 列定义 [{ prop, label }]
 * @param {string} filename - 文件名（不含扩展名）
 * @param {string} title - PDF 标题
 */
export function exportPDF<T extends Record<string, unknown>>(rows: T[], columns: ExportColumn<T>[], filename = 'export', title = '数据报表') {
  const doc = new jsPDF() as AutoTableDoc

  // 标题
  doc.setFontSize(16)
  doc.text(title, 14, 20)

  // 表格
  const headers = columns.map(c => c.label)
  const body = rows.map(row => columns.map(c => row[c.prop] ?? ''))

  doc.autoTable({
    head: [headers],
    body,
    startY: 28,
    styles: { fontSize: 9, cellPadding: 3 },
    headStyles: { fillColor: [91, 141, 239] }
  })

  doc.save(`${filename}.pdf`)
}
