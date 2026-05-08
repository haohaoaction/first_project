<template>
  <div class="merchant-analytics">
    <div class="header">
      <h2>本店商品偏好分析</h2>
    </div>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>本店商品分类偏好 (销量占比)</span>
            </div>
          </template>
          <div ref="categoryChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>本店热门商品 TOP5</span>
            </div>
          </template>
          <div ref="topProductsChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <div class="footer-note">
      <p>* 数据说明：仅展示本店商品数据，数据统计范围包含买家浏览及下单行为。</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import { merchantApi } from '../../api'
import { useUserStore } from '../../stores/user'

const userStore = useUserStore()
const token = userStore.token

const categoryChartRef = ref(null)
const topProductsChartRef = ref(null)

let categoryChart = null
let topProductsChart = null

const initCharts = () => {
  if (categoryChartRef.value) categoryChart = echarts.init(categoryChartRef.value)
  if (topProductsChartRef.value) topProductsChart = echarts.init(topProductsChartRef.value)
}

const fetchCategoryData = async () => {
  try {
    const res = await merchantApi.getCategoryPreference()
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
            radius: ['40%', '70%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: false,
              position: 'center'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: '20',
                fontWeight: 'bold'
              }
            },
            labelLine: {
              show: false
            },
            data: data.map(item => ({ value: item.sales, name: item.name }))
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
    const res = await merchantApi.getTopProducts()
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
            itemStyle: { color: '#67C23A' }
          }
        ]
      }
      topProductsChart.setOption(option)
    }
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  initCharts()
  fetchCategoryData()
  fetchTopProductsData()
  
  window.addEventListener('resize', () => {
      categoryChart && categoryChart.resize()
      topProductsChart && topProductsChart.resize()
  })
})

</script>

<style scoped>
.merchant-analytics {
  padding: 20px;
}
.header {
  margin-bottom: 20px;
}
.chart-row {
  margin-bottom: 20px;
}
.chart-container {
  height: 350px;
}
.footer-note {
    text-align: center;
    color: #909399;
    font-size: 12px;
    margin-top: 20px;
}
</style>