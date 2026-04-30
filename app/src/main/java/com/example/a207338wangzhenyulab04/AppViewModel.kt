package com.example.a207338wangzhenyulab04

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

// =========================
// data class 1：健康数据
// 老师要求要有 data class
// =========================
data class HealthInfo(
    val weight: String,
    val calories: String,
    val water: String,
    val steps: String
)

// =========================
// data class 2：Routine 数据
// =========================
data class RoutineInfo(
    val done: Boolean,
    val title: String,
    val description: String
)

// =========================
// ViewModel：统一管理主页面和商店页数据
// =========================
class AppViewModel : ViewModel() {

    // =========================
    // Record 页面：搜索相关
    // =========================
    var searchText by mutableStateOf("")//当前输入框里的文字
        private set

    var searchMessage by mutableStateOf("")
        private set

    val searchResults = mutableStateListOf<String>()//搜索结果列表

    private val habits = listOf(
        "Drink 2000ml Water",
        "Morning Walk",
        "Stretch for 10 Minutes",
        "Sleep Early",
        "Eat Healthy Breakfast",
        "Track Calories",
        "Walk 8000 Steps",
        "Meditation",
        "Exercise 30 Minutes",
        "Morning Routine"
    )

    // =========================
    // Record 页面：Challenge
    // =========================
    var challengeStage by mutableIntStateOf(0)//当前是第几天
        private set

    var challengeSubtitle by mutableStateOf("Build a better routine")
        private set

    // =========================
    // Record 页面：健康数据
    // =========================
    var healthInfo by mutableStateOf(
        HealthInfo(
            weight = "90.00 kg",
            calories = "1809 kcal",
            water = "0 ml",
            steps = "--"
        )
    )
        private set

    // =========================
    // Record 页面：Routine
    // =========================
    var routineInfo by mutableStateOf(//今日任务卡
        RoutineInfo(
            done = false,
            title = "Morning routine",
            description = "Drink water and stretch"
        )
    )
        private set

    // =========================
    // Store 页面：购物车数据
    // =========================
    var waterCount by mutableIntStateOf(0)//水杯
        private set

    var bandCount by mutableIntStateOf(0)//手环
        private set

    var notebookCount by mutableIntStateOf(0)//本
        private set

    var selectedCategory by mutableStateOf("All")//store选择物品分类栏
        private set

    var showCart by mutableStateOf(false)//控制购物车弹不弹出来
        private set

    // =========================
    // 搜索功能
    // =========================
    fun onSearchTextChange(newText: String) {//用户每打一个字 → 更新 searchText
        searchText = newText
    }

    fun onSearchClick() {
        searchResults.clear()

        if (searchText.isBlank()) {
            searchMessage = "Please enter a habit"
        } else {
            val matched = habits.filter {
                it.contains(searchText.trim(), ignoreCase = true)//从 habits 里找包含关键词的内容
            }

            if (matched.isEmpty()) {
                searchMessage = "No result found"
            } else {
                searchMessage = "Search results"
                searchResults.addAll(matched)
            }
        }
    }

    fun clearSearch() {//点击X清空
        searchText = ""
        searchMessage = ""
        searchResults.clear()
    }

    // =========================
    // Challenge,state management viewmodel
    // =========================
    fun onGoClick() {
        val newStage = (challengeStage + 1) % 7
        challengeStage = newStage

        challengeSubtitle = when {
            newStage == 0 -> "Build a better routine"
            newStage in 1..5 -> "Challenge in progress"
            else -> "Completed"
        }
    }

    // =========================
    // 更新健康数据
    // =========================
    fun updateHealthValue(type: String, input: String) {
        if (input.isBlank()) return

        healthInfo = when (type) {//根据你传进来的 type，判断你要改哪一个字段
            "weight" -> healthInfo.copy(weight = "$input kg")
            "calories" -> healthInfo.copy(calories = "$input kcal")
            "water" -> healthInfo.copy(water = "$input ml")
            "steps" -> healthInfo.copy(steps = input)
            else -> healthInfo//如果传进来的 type 不认识，就不改，保持原样。
        }
    }

    // =========================
    // Routine
    // =========================
    fun toggleRoutine() {
        routineInfo = if (routineInfo.done) {//看当前 routineInfo.done 是不是已经完成
            RoutineInfo(
                done = false,
                title = "Morning routine",
                description = "Drink water and stretch"
            )
        } else {
            RoutineInfo(
                done = true,
                title = "Morning routine done",
                description = "Completed today"
            )
        }
    }

    // =========================
    // Store：分类
    // =========================
    fun setCategory(category: String) {//用户点哪个分类 → 就把 selectedCategory 改成那个
        selectedCategory = category
    }

    fun toggleCart() {
        showCart = !showCart//控制购物车显示/隐藏
    }

    // =========================
    // Store：总数量
    // =========================
    fun totalCartItems(): Int {//算购物车里一共有多少东西
        return waterCount + bandCount + notebookCount
    }

    // =========================
    // Store：Water Bottle
    // =========================
    fun addWaterBottle() {
        waterCount++
    }

    fun removeWaterBottle() {
        if (waterCount > 0) waterCount--//防止变成负数
    }

    // =========================
    // Store：Fitness Band
    // =========================
    fun addFitnessBand() {
        bandCount++
    }

    fun removeFitnessBand() {
        if (bandCount > 0) bandCount--
    }

    // =========================
    // Store：Calorie Notebook
    // =========================
    fun addNotebook() {
        notebookCount++
    }

    fun removeNotebook() {
        if (notebookCount > 0) notebookCount--
    }

    // =========================
    // 清空购物车
    // =========================
    fun clearCart() {//清空购物车
        waterCount = 0
        bandCount = 0
        notebookCount = 0
    }
}