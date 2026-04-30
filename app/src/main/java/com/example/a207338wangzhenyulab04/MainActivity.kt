package com.example.a207338wangzhenyulab04

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ui.theme.HabitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            HabitTheme {
                AppNavigation()
            }
        }
    }
}

// =========================
// 统一管理页面跳转
// 这里就是老师要的 Navigation
// =========================
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // 取出 ViewModel
    val appViewModel: AppViewModel = viewModel()

    NavHost(//页面切换
        navController = navController,
        startDestination = "record"
    ) {
        composable("record") {
            MainScreen(
                navController = navController,
                appViewModel = appViewModel
            )
        }

        composable("square") {
            SquareScreen(navController = navController)
        }

        composable("center") {
            CenterScreen(navController = navController)
        }

        composable("store") {
            StoreScreen(navController = navController)
        }

        composable("me") {
            MeScreen(navController = navController)
        }
    }
}

// =========================
// 主页面：你原来的功能都保留
// 只是改成接 ViewModel + NavController
// =========================
@Composable
fun MainScreen(//定义页面，跳跳转页面+拿数据
    navController: NavController,
    appViewModel: AppViewModel
) {
    // 这个弹窗类型仍然放在页面本地状态里
    var dialogType by remember { mutableStateOf("") }
    var dialogInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)//适配刘海
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            HomeScreen(
                // 搜索相关，用viewmodel-UI
                searchText = appViewModel.searchText,
                onSearchTextChange = { appViewModel.onSearchTextChange(it) },
                onSearchClick = { appViewModel.onSearchClick() },
                onClearSearch = { appViewModel.clearSearch() },//用户操作 → 通知 ViewModel 处理
                searchMessage = appViewModel.searchMessage,
                searchResults = appViewModel.searchResults,

                // Challenge 相关
                challengeStage = appViewModel.challengeStage,//从 ViewModel 取“挑战阶段”
                challengeSubtitle = appViewModel.challengeSubtitle,
                onGoClick = { appViewModel.onGoClick() },//用户点击按钮 → 通知 ViewModel 处理

                // Health Data 相关
                weightValue = appViewModel.healthInfo.weight,//healthInfo用data class
                caloriesValue = appViewModel.healthInfo.calories,
                waterValue = appViewModel.healthInfo.water,
                stepsValue = appViewModel.healthInfo.steps,

                // 当用户点击“体重卡片”：
                //设置弹窗类型 → "weight"
                //从 ViewModel 取数据
                //去掉单位
                //存到输入框里
                onWeightClick = {
                    dialogType = "weight"
                    dialogInput = appViewModel.healthInfo.weight.replace(" kg", "")
                },
                onCaloriesClick = {
                    dialogType = "calories"
                    dialogInput = appViewModel.healthInfo.calories.replace(" kcal", "")
                },
                onWaterClick = {
                    dialogType = "water"
                    dialogInput = appViewModel.healthInfo.water.replace(" ml", "")
                },
                onStepsClick = {
                    dialogType = "steps"
                    dialogInput = if (appViewModel.healthInfo.steps == "--") "" else appViewModel.healthInfo.steps
                },

                // Routine,点击 → 调用 ViewModel 切换状态
                routineDone = appViewModel.routineInfo.done,
                routineTitle = appViewModel.routineInfo.title,
                routineDescription = appViewModel.routineInfo.description,
                onRoutineClick = { appViewModel.toggleRoutine() },

                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            )

            // 你原来的 5 个导航项，全部保留
            BottomBar(
                currentRoute = "record",
                navController = navController
            )
        }

        // 你原来的右下角 + 按钮也保留
        FloatingAddButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 74.dp)
        )
    }

    // 只要输入不为空就弹窗
    if (dialogType.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = {//点外面或关闭，清空这个dialogType
                dialogType = ""
            },
            title = {
                Text(
                    when (dialogType) {
                        "weight" -> "Update Weight"
                        "calories" -> "Update Calories"
                        "water" -> "Update Water"
                        "steps" -> "Update Steps"
                        else -> "Update Value"
                    }
                )
            },
            text = {
                OutlinedTextField(
                    value = dialogInput,//输入框显示的内容
                    onValueChange = { dialogInput = it },//输入就更新
                    label = {
                        Text(
                            when (dialogType) {
                                "weight" -> "Weight (kg)"
                                "calories" -> "Calories (kcal)"
                                "water" -> "Water (ml)"
                                "steps" -> "Steps"
                                else -> "Value"
                            }
                        )
                    },
                    singleLine = true//仅能输入一行
                )
            },
            confirmButton = {//点击储存存贮，数据传给viewmodel
                Button(
                    onClick = {
                        appViewModel.updateHealthValue(dialogType, dialogInput)
                        dialogType = ""
                        dialogInput = ""
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        dialogType = ""
                        dialogInput = ""
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun HomeScreen(
    searchText: String,
    onSearchTextChange: (String) -> Unit,
    onSearchClick: () -> Unit,
    onClearSearch: () -> Unit,
    searchMessage: String,
    searchResults: List<String>,

    challengeStage: Int,
    challengeSubtitle: String,
    onGoClick: () -> Unit,

    weightValue: String,
    caloriesValue: String,
    waterValue: String,
    stepsValue: String,
    onWeightClick: () -> Unit,
    onCaloriesClick: () -> Unit,
    onWaterClick: () -> Unit,
    onStepsClick: () -> Unit,

    routineDone: Boolean,
    routineTitle: String,
    routineDescription: String,
    onRoutineClick: () -> Unit,

    modifier: Modifier = Modifier
) {
    // 控制 challenge 展开/收起
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.verticalScroll(rememberScrollState())//滚动
    ) {
        // =========================
        // 第一行：头像 + 搜索框
        // =========================
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.user),
                contentDescription = "Profile",
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(10.dp))//在头像和搜索框之间留空隙

            Box(//搜索框容器
                modifier = Modifier
                    .weight(1f)
                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.search),
                        contentDescription = "Search",
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { onSearchClick() },
                        contentScale = ContentScale.Fit//让图片完整显示，不会被裁剪
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(modifier = Modifier.weight(1f)) {
                        if (searchText.isEmpty()) {//显示提示文字（placeholder）
                            Text(
                                text = "Search healthy habits...",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 14.sp
                            )
                        }

                        BasicTextField(
                            value = searchText,//显示当前输入内容（来自 ViewModel）
                            onValueChange = onSearchTextChange,//用户输入 → 调用函数更新数据
                            singleLine = true,
                            textStyle = TextStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (searchText.isNotEmpty()) {//只有当用户输入了内容才显示：
                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "✕",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                            modifier = Modifier.clickable { onClearSearch() }
                        )
                    }
                }
            }
        }

        // =========================
        // 搜索提示
        // =========================
        if (searchMessage.isNotEmpty()) {//如果有提示信息才显示
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = searchMessage,//提示文字
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp
            )
        }

        // =========================
        // 搜索结果列表
        // =========================
        if (searchResults.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        MaterialTheme.colorScheme.surface,
                        RoundedCornerShape(12.dp)
                    )
                    .padding(10.dp)
            ) {
                searchResults.forEach { result ->//遍历所有结果
                    Text(
                        text = "• $result",//显示result1
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // =========================
        // 标题区
        // =========================
        Text(
            text = "Habit Develop",
            fontSize = 26.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.5.sp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
        )

        Text(
            text = "Build healthy lifestyle",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))//控制上下间距

        // =========================
        // Banner
        // =========================
        Image(
            painter = painterResource(id = R.drawable.healthy_banner),
            contentDescription = "Healthy lifestyle banner",
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop//图片填满容器，但可能裁剪
        )

        Spacer(modifier = Modifier.height(16.dp))

        // =========================
        // 7-Day Challenge铺满宽度
        //有背景 + 圆角
        //可以点击
        //有内边距
        // =========================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.surface,
                    RoundedCornerShape(16.dp)
                )
                .clickable { expanded = !expanded }
                .padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.walk),
                    contentDescription = "Challenge",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "7-Day Challenge",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = challengeSubtitle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable {
                            onGoClick()//用viewmodel
                            expanded = !expanded
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "GO",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {//动画展开
                Column(
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Day ${challengeStage + 1} / 7",//显示天数
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Progress: ${((challengeStage + 1) * 100) / 7}%",//计算进度
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // =========================
        // Health Data 标题
        // =========================
        Text(
            text = "Health Data",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // =========================
        // 四个健康卡片，调用view model，点击卡片 → 打开弹窗 → 修改数据 → 更新 ViewModel
        // =========================
        Column {
            Row(modifier = Modifier.fillMaxWidth()) {
                HealthCard(
                    title = "Weight",
                    subtitle = "395 days ago",
                    value = weightValue,
                    imageRes = R.drawable.weight,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onWeightClick() }
                )

                Spacer(modifier = Modifier.width(10.dp))

                HealthCard(
                    title = "Calories",
                    subtitle = "No record today",
                    value = caloriesValue,
                    imageRes = R.drawable.kcal,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onCaloriesClick() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                HealthCard(
                    title = "Water",
                    subtitle = "Daily target",
                    value = waterValue,
                    imageRes = R.drawable.water,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onWaterClick() }
                )

                Spacer(modifier = Modifier.width(10.dp))

                HealthCard(
                    title = "Steps",
                    subtitle = "Not connected",
                    value = stepsValue,
                    imageRes = R.drawable.walk,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onStepsClick() }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // =========================
        // Routine 区
        // =========================
        Text(
            text = "Routine",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    if (routineDone) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.tertiaryContainer,//点击完成未完成两种状态
                    RoundedCornerShape(12.dp)
                )
                .clickable { onRoutineClick() }//点击 → 改变 routineDone → UI颜色改变
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.water),
                    contentDescription = "Routine image",
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )

                Spacer(modifier = Modifier.width(12.dp))//图标和文字之间留空

                Column {
                    Text(
                        text = if (routineDone) "Completed" else "08:30 AM",//来自viewmodel
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = routineTitle,//same
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = routineDescription,//same
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(90.dp))
    }
}

@Composable
fun HealthCard(
    title: String,
    subtitle: String,
    value: String,
    imageRes: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(150.dp)
            .background(
                MaterialTheme.colorScheme.surface,
                RoundedCornerShape(16.dp)
            )
            .padding(12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

// =========================
// 统一底部导航栏，父组件控制整体导航
// 保留你原来 5 个项目和原图标
// =========================
@Composable
fun BottomBar(
    currentRoute: String,
    navController: NavController
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(top = 10.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,//让这一排按钮 平均分布
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavItem(
            text = "Record",
            iconRes = R.drawable.record,
            selected = currentRoute == "record",//👉判断当前页面是不是这个
            onClick = { navigateTo(navController, "record") }
        )

        BottomNavItem(
            text = "Square",
            iconRes = R.drawable.community,
            selected = currentRoute == "square",
            onClick = { navigateTo(navController, "square") }//使用导航控制，实现跳转
        )

        BottomNavItem(
            text = "Center",
            iconRes = R.drawable.center,
            selected = currentRoute == "center",
            onClick = { navigateTo(navController, "center") }
        )

        BottomNavItem(
            text = "Store",
            iconRes = R.drawable.shop,
            selected = currentRoute == "store",
            onClick = { navigateTo(navController, "store") }
        )

        BottomNavItem(
            text = "Me",
            iconRes = R.drawable.me,
            selected = currentRoute == "me",
            onClick = { navigateTo(navController, "me") }
        )
    }
}

// =========================
// 每一个底部导航项
// 注意：现在加了 onClick
// 所以它不再只是“长得像按钮”
// 而是真的能跳页面
// =========================
@Composable
fun BottomNavItem(
    text: String,
    iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = text,//无障碍
            modifier = Modifier//图标大小
                .size(22.dp)
                .clip(RoundedCornerShape(6.dp)),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = text,
            fontSize = 11.sp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal//亮粗，细灰
        )
    }
}

// =========================
// 真正执行跳转的函数
// launchSingleTop = 避免重复开一样的页面
// restoreState/saveState = 尽量保留状态
// =========================
fun navigateTo(
    navController: NavController,
    route: String
) {
    navController.navigate(route) {//用 NavController 跳到指定页面
        popUpTo(navController.graph.startDestinationId) {//跳转前先“清理栈”
            saveState = true
        }
        launchSingleTop = true//如果当前页面已经是目标页面：
        restoreState = true//恢复之前保存的状态
    }
}

// 右下角 + 按钮，保留
@Composable
fun FloatingAddButton(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(68.dp)//图标容器大小
            .background(MaterialTheme.colorScheme.primary, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "+",
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold
        )
    }
}