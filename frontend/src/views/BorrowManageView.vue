<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { listAllRecord, listUserRecord, helpReturn } from '@/services/borrow'
import type { BorrowRecord } from '@/models/borrow'
import { listUsers } from '@/services/user'
import type { UserResult } from '@/services/user'
import { ElMessage, ElMessageBox } from 'element-plus'

const records = ref<BorrowRecord[]>([])
const users = ref<UserResult[]>([])
const selectedUserId = ref<number | null>(null)

async function loadAllRecords() {
  records.value = await listAllRecord()
}

async function loadUsers() {
  users.value = await listUsers()
}

async function loadUserRecords() {
  if (selectedUserId.value === null) {
    ElMessage.warning('请先选择用户')
    return
  }
  records.value = await listUserRecord(selectedUserId.value)
}

async function onUserSelect() {
  if (selectedUserId.value) {
    await loadUserRecords()
  } else {
    await loadAllRecords()
  }
}

async function doHelpReturn(record: BorrowRecord) {
  try {
    await ElMessageBox.confirm(`确认帮 ${record.username} 归还《${record.title}》吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    await helpReturn(record.bookCopyId)
    ElMessage.success('还书成功')
    await loadAllRecords()
  } catch {
    // 用户取消，不处理
  }
}

onMounted(() => {
  loadAllRecords()
  loadUsers()
})
</script>

<template>
  <div style="margin-bottom: 16px">
    <el-button type="primary" @click="loadAllRecords">查所有记录</el-button>
    <el-select v-model="selectedUserId" placeholder="选择用户" filterable clearable style="width: 200px" @change="onUserSelect">
      <el-option v-for="u in users" :key="u.id" :label="u.username" :value="u.id" />
    </el-select>
    <el-button type="primary" @click="loadUserRecords">查该用户记录</el-button>
  </div>
  <el-table :data="records">
    <el-table-column prop="id" label="ID" />
    <el-table-column prop="username" label="用户名" />
    <el-table-column prop="barcode" label="副本条码" />
    <el-table-column prop="title" label="书名" />
    <el-table-column prop="borrowTime" label="借书时间" />
    <el-table-column prop="dueTime" label="应还时间" />
    <el-table-column prop="returnTime" label="归还时间" />
    <el-table-column prop="statusText" label="状态" />
    <el-table-column label="操作">
      <template #default="scope">
        <el-button v-if="scope.row.status === 0" type="warning" size="small" @click="doHelpReturn(scope.row)">帮助还书</el-button>
      </template>
    </el-table-column>
  </el-table>
</template>
