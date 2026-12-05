<template>
    <div class="home-container">
        <div class="top-row">
            <el-input v-model="search" placeholder="搜索" class="search-input" @keyup.enter="onSearch" />
            <el-button :disabled="!search" @click="onSearch">确认</el-button>
            <div class="category-button" @click="goCategories">
                <div></div>
                <div></div>
                <div></div>
                <div></div>
            </div>
        </div>
<div class="newest-announcement">
      <p>最新公告</p>
      <p v-if="latestAnnouncementList.length===0">暂无公告</p>
      <div v-for="a in latestAnnouncementList" :key="a.id" class="announcement-item">
          <h2 class="announcement-title">{{ a.title }}</h2>
          <div class="announcement-time">{{ a.publishTime }}</div>
          <div class="announcement-content">{{ a.content }}</div>
    </div>
 </div>   
        <div class="body-container">
            <div class="left-newest">
                <p>最新图书</p>
                <div class="book-row">
                    <p v-if="newestBookList.length===0">暂无图书</p>
                    <book-cover-card v-for="b in newestBookList" :key="b.id" :book="b" />
                </div>
            </div>
            <div class="right-hotest">
                <p>最热图书</p>
                <div class="book-row">
                    <p v-if="hotestBookList.length===0">暂无图书</p>
                    <book-cover-card v-for="b in hotestBookList" :key="b.id" :book="b" />
                </div>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import type { Book } from '@/models/book';
import { listLatestBooks, listHotBooks } from '@/services/book';
import { listAnnouncements } from '@/services/announcement';
import type { Announcement } from '@/models/announcement';
import BookCoverCard from '@/components/BookCoverCard.vue';
import { useRouter } from 'vue-router';

const limit=10
const router=useRouter()
const search=ref('')
const latestAnnouncementList=ref<Announcement[]>([])
const newestBookList=ref<Book[]>([])
const hotestBookList=ref<Book[]>([])

function onSearch(){
    router.push({ path: '/books', query: { keyword: search.value } })
}
function goCategories(){
    router.push('/categories')
}

async function fetch(){
    newestBookList.value=await listLatestBooks(limit)
    hotestBookList.value=await listHotBooks(limit)
    latestAnnouncementList.value=(await listAnnouncements(0)).slice(0,3)
}

onMounted(()=>{
    fetch()
})
</script>

<style scoped>
.book-row {
    display: flex;
    gap: 10px;
    margin-top: 20px;
    flex-wrap: wrap;
}
.category-button {
    display: grid;
    grid-template-columns: repeat(2,1fr);
    gap: 2px;
    cursor: pointer;
}
.category-button div {
    width: 10px;
    height: 10px;
    background: #fff;
    border: 1px solid #333;
}
.home-container {
    display: flex;
    flex-direction: column;
    gap: 18px;
    padding: 20px;
}
.top-row {
    display: flex;
    align-items: center;
    gap:10px;
}
.search-input {
    width: 300px;
}
.body-container {
    display: flex;
    gap: 20px;
}
.left-newest,.right-hotest {
    flex: 1;
}
.left-newest p,.right-hotest p {
    width: 100%;
    text-align: center;
}
.newest-announcement {
      text-align: left;                 /* 让公告靠左(覆盖全局的居中) */
      background: #fff;
      border: 1px solid #e5e5e5;
      border-radius: 8px;
      padding: 16px 20px;
  }
  .newest-announcement p:first-child {
      font-weight: bold;                 /* 「最新公告」标题加粗 */
      font-size: 18px;
      margin: 0 0 12px;
  }
  .announcement-item {
      padding: 12px 0;
      border-bottom: 1px dashed #e5e5e5; /* 每条之间用虚线分开 */
  }
  .announcement-item:last-child {
      border-bottom: none;
  }
  .announcement-title {
      font-weight: 600;
      font-size: 15px;
  }
  .announcement-time {
      color: #999;                       /* 时间灰字、变小 */
      font-size: 12px;
      margin: 4px 0;
  }
  .announcement-content {
      color: #666;
      font-size: 14px;
      margin-top: 6px;
      line-height: 1.5;                  /* 行高放大一点,不挤 */
  }
</style>