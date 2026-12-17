import { test } from 'node:test'
import assert from 'node:assert/strict'
import { hasGrade, summarizeGrades, validateGrade } from '../src/utils/grade.js'
import { toBackendDateTime, toLocalDateTime } from '../src/utils/format.js'

test('空值表示待录入，0 分是一条有效成绩', () => {
  for (const value of [null, undefined, '', '  ']) {
    assert.equal(hasGrade(value), false)
    assert.ok(validateGrade(value))
  }
  for (const value of [0, '0', 19.99, 60, 100]) {
    assert.equal(validateGrade(value), '')
  }
  for (const value of [-1, 100.01, 80.001]) assert.ok(validateGrade(value))
})

test('没出分的课程不影响平均分与未通过数', () => {
  const rows = [null, 0, 59, 60, '81'].map(score => ({ score }))
  assert.deepEqual(summarizeGrades(rows), { pending: 1, passed: 2, failed: 2, average: '50.00' })
  assert.equal(summarizeGrades([{ score: null }]).average, '—')
})

test('考试时间提交和回显保持到分钟的精度', () => {
  const input = '2026-06-01T10:00'
  assert.equal(toBackendDateTime(input), '2026-06-01 10:00:00')
  assert.equal(toLocalDateTime(toBackendDateTime(input)), input)
  assert.equal(toBackendDateTime(''), null)
  assert.equal(toLocalDateTime(null), '')
})
