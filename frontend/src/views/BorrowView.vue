<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { listMyRecord, returnBook } from '@/services/borrow'
import type { BorrowRecord } from '@/models/borrow'
import { ElMessage, ElMessageBox } from 'element-plus'

const records = ref<BorrowRecord[]>([])

async function load() {
  records.value = await listMyRecord()
}

async function doReturn(record: BorrowRecord) {
  try {
    await ElMessageBox.confirm(`确定归还《${record.title}》吗？`, '提示', { type: 'warning' })
  } catch {
    return
  }
  await returnBook(record.bookCopyId)
  ElMessage.success('还书成功')
  load()
}

onMounted(load)
</script>

<template>
  <el-table :data="records">
    <el-table-column prop="title" label="书名" />
    <el-table-column prop="barcode" label="副本条码" />
    <el-table-column prop="borrowTime" label="借书时间" />
    <el-table-column prop="dueTime" label="应还时间" />
    <el-table-column prop="returnTime" label="归还时间" />
    <el-table-column prop="statusText" label="状态" />
    <el-table-column label="操作" width="120">
      <template #default="scope">
        <el-button v-if="scope.row.status === 0" size="small" type="warning" @click="doReturn(scope.row)">还书</el-button>
      </template>
    </el-table-column>
  </el-table>
</template>
