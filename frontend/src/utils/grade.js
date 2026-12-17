import { isPassed } from './format.js'

// 选课时分数为 null。显式区分尚未评分和实际的 0 分。
export function hasGrade(score) {
  return score != null && String(score).trim() !== '' && Number.isFinite(Number(score))
}

export function validateGrade(value) {
  if (!hasGrade(value)) return '请输入分数'
  if (Number(value) < 0 || Number(value) > 100) return '分数必须在 0 ~ 100 之间'
  if (Number(Number(value).toFixed(2)) !== Number(value)) return '分数最多保留两位小数'
  return ''
}

export function summarizeGrades(records) {
  const grades = records.map((row) => row.score).filter(hasGrade).map(Number)
  const passed = grades.filter(isPassed).length
  const total = grades.reduce((sum, score) => sum + score, 0)
  return {
    pending: records.length - grades.length,
    passed,
    failed: grades.length - passed,
    average: grades.length ? (total / grades.length).toFixed(2) : '—'
  }
}
