<template>
  <div class="admin-analytics">
    <div class="header">
      <h2>全平台买家偏好分析</h2>
      <div class="filters">
        <el-radio-group v-model="timeRange" size="small">
          <el-radio-button label="7">近7天</el-radio-button>
          <el-radio-button label="30">近30天</el-radio-button>
          <el-radio-button label="all">全部</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>商品分类偏好 (浏览/销量)</span>
            </div>
          </template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>热门商品 TOP10</span>
            </div>
          </template>
          <div ref="topProductsChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>买家行为趋势 (浏览/销量)</span>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container-large"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <div class="footer-note">
      <p>* 数据说明：数据统计范围包含买家浏览、收藏及下单行为。目前展示为模拟数据或简化统计。</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import * as echarts from 'echarts'
import { adminApi } from '../../api'
import { ElMessage } from 'element-plus'

const timeRange = ref('30')
const adminToken = sessionStorage.getItem('adminToken')

const categoryChartRef = ref(null)
const topProductsChartRef = ref(null)
const trendChartRef = ref(null)

let categoryChart = null
let topProductsChart = null
let trendChart = null

const initCharts = () => {
  if (categoryChartRef.value) categoryChart = echarts.init(categoryChartRef.value)
  if (topProductsChartRef.value) topProductsChart = echarts.init(topProductsChartRef.value)
  if (trendChartRef.value) trendChart = echarts.init(trendChartRef.value)
}

const fetchCategoryData = async () => {
  try {
    const res = await adminApi.getCategoryPreference()
    if (res.data.code === 200) {
      const data = res.data.data
      const option = {
        tooltip: {
          trigger: 'item'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '销量占比',
            type: 'pie',
            radius: '50%',
            data: data.map(item => ({ value: item.sales, name: item.name })),
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }
      categoryChart.setOption(option)
    }
  } catch (e) {
    console.error(e)
  }
}

const fetchTopProductsData = async () => {
  try {
    const res = await adminApi.getTopProducts()
    if (res.data.code === 200) {
      const data = res.data.data
      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: { type: 'shadow' }
        },
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
        xAxis: { type: 'value' },
        yAxis: { type: 'category', data: data.map(item => item.name).reverse() },
        series: [
          {
            name: '销量',
            type: 'bar',
            data: data.map(item => item.salesCount).reverse(),
            itemStyle: { color: '#409EFF' }
          }
        ]
      }
      topProductsChart.setOption(option)
    }
  } catch (e) {
    console.error(e)
  }
}

const fetchTrendData = async () => {
  try {
    const res = await adminApi.getTrend()
    if (res.data.code === 200) {
        const data = res.data.data
        const option = {
            tooltip: { trigger: 'axis' },
            legend: { data: ['销量', '浏览量'] },
            grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
            xAxis: { type: 'category', boundaryGap: false, data: data.dates },
            yAxis: { type: 'value' },
            series: [
                {
                    name: '销量',
                    type: 'line',
                    data: data.sales,
                    smooth: true,
                    itemStyle: { color: '#67C23A' }
                },
                {
                    name: '浏览量',
                    type: 'line',
                    data: data.views,
                    smooth: true,
                    itemStyle: { color: '#E6A23C' }
                }
            ]
        }
        trendChart.setOption(option)
    }
  } catch (e) {
    console.error(e)
  }
}

const loadData = () => {
    fetchCategoryData()
    fetchTopProductsData()
    fetchTrendData()
}

onMounted(() => {
  initCharts()
  loadData()
  
  window.addEventListener('resize', () => {
      categoryChart && categoryChart.resize()
      topProductsChart && topProductsChart.resize()
      trendChart && trendChart.resize()
  })
})

watch(timeRange, () => {
    // In a real app, pass timeRange to API
    ElMessage.info(`切换时间范围: ${timeRange.value} (模拟数据刷新)`)
    loadData()
})

</script>

<style scoped>
.admin-analytics {
  padding: 20px;
}
.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}
.chart-row {
  margin-bottom: 20px;
}
.chart-container {
  height: 300px;
}
.chart-container-large {
  height: 400px;
}
.footer-note {
    text-align: center;
    color: #909399;
    font-size: 12px;
    margin-top: 20px;
}
</style>