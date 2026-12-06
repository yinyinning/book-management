<script setup lang="ts">
    import { ref, onMounted } from 'vue'
    import { listBookCopies, addBookCopiesBatch, updateBookCopy, deleteBookCopy } from '@/services/bookCopy'
    import type { BookCopy } from '@/models/bookCopy'

    // 图书副本列表（响应式数据，初始为空数组）
    const bookCopies = ref<BookCopy[]>([])

    // 新增对话框是否显示
    const dialogVisible = ref(false)
    //编辑
    const editId = ref<number | null>(null)
    // 新增表单的两个字段
    const form = ref({
      bookId:0,
      barcode: '',
      status: 0
    })
    const quantity=ref(1)

    // 副本状态码 → 中文（0=在馆，1=借出，2=损坏）
    function statusText(status: number): string {
      const map: Record<number, string> = { 0: '在馆', 1: '借出', 2: '损坏' }
      return map[status] ?? '未知'
    }
    // 副本状态码 → 颜色
    function statusColor(status: number): string {
      const map: Record<number, string> = { 0: '#67c23a', 1: '#e6a23c', 2: '#f56c6c' }
      return map[status] ?? '#909399'
    }

    // 加载数据：调用后端接口，把结果存进 bookCopies
    async function load() {
      bookCopies.value = await listBookCopies()
    }

    // 打开新增对话框：先清空表单，再显示
    function openAdd() {
      form.value = { bookId:0,barcode: '', status: 0 }
      quantity.value = 1
      dialogVisible.value = true
      editId.value = null
    }

    function openEdit(book:BookCopy) {
      form.value = { bookId: book.bookId, barcode: book.barcode, status: book.status }
      dialogVisible.value = true
      editId.value = book.id
    }
    
    // 提交新增：调 addBookCopy，成功后提示、关对话框、刷新列表
    async function submitAdd() {
      if(editId.value === null){
        await addBookCopiesBatch({ bookId: form.value.bookId, quantity: quantity.value })
        ElMessage.success('新增成功')
      } else {
        await updateBookCopy({ id: editId.value, bookId: form.value.bookId, barcode: form.value.barcode, status: form.value.status })
        ElMessage.success('更新成功')
      }
      dialogVisible.value = false
      await load()
    }

    async function remove(book: BookCopy) {
        try {
          await ElMessageBox.confirm(`确认删除图书副本 ${book.barcode} 吗？`, '提示', {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning',
          })
          await deleteBookCopy(book.id)
          ElMessage.success('删除成功')
          await load()
        } catch (error) {
          // 用户取消删除，不做任何处理
        }
      }

    // 页面一加载完就执行 load
    async function markDamaged(book: BookCopy) {
      try {
        await ElMessageBox.confirm(`确认将副本 ${book.barcode} 标记为「损坏」吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning',
        })
        await updateBookCopy({ id: book.id, status: 2 })
        ElMessage.success('已标记为损坏')
        await load()
      } catch {
        // 用户取消，不处理
      }
    }

    onMounted(load)
  </script>

  <template>
    <!-- 顶部：新增按钮 -->
    <div class="list-toolbar">
      <el-button type="primary" @click="openAdd">新增图书副本</el-button>
    </div>

    <!-- 图书副本列表 -->
    <el-table :data="bookCopies" border>
        <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="bookId" label="BOOKID" width="80" />
      <el-table-column prop="barcode" label="条码" />
      <el-table-column label="状态">
        <template #default="scope">
          <span :style="{ color: statusColor(scope.row.status) }">{{ statusText(scope.row.status) }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" >  
      <template #default="scope">
        <el-button type="primary" @click="openEdit(scope.row as BookCopy)">编辑</el-button>
        <el-button type="warning" v-if="scope.row.status !== 2" @click="markDamaged(scope.row as BookCopy)">标记损坏</el-button>
        <el-button type="danger" @click="remove(scope.row as BookCopy)">删除</el-button>
      </template>
    </el-table-column>
    </el-table>

    <!-- 新增对话框 -->
    <el-dialog v-model="dialogVisible" :title="editId === null ? '新增图书副本' : '编辑图书副本'" width="500px">
      <el-form :model="form" label-width="80px" v-keyboard-nav="submitAdd">
        <el-form-item label="BOOKID">
          <el-input-number v-model="form.bookId" :min="1" />
        </el-form-item>
        <el-form-item label="副本数量" v-if="editId === null">
          <el-input-number v-model="quantity" :min="1" :max="100" />
        </el-form-item>
        <el-form-item label="条码" v-if="editId !== null">
          <el-input v-model="form.barcode" />
        </el-form-item>
        <el-form-item label="状态" v-if="editId !== null">
          <el-select v-model="form.status">
            <el-option label="在馆" :value="0" />
            <el-option label="借出" :value="1" />
            <el-option label="损坏" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitAdd">确定</el-button>
      </template>
    </el-dialog>
  </template>