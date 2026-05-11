package com.example.studyhub.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studyhub.data.model.Category
import com.example.studyhub.data.model.Course
import com.example.studyhub.ui.components.HorizontalCourseCard
import com.example.studyhub.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    userEmail: String,
    courses: List<Course>,
    onNavigateToProfile: () -> Unit,
    onViewCourse: (String) -> Unit
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val showScrollToTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    var selectedCategory by remember { mutableStateOf("ALL COURSES") }
    var searchQuery by remember { mutableStateOf("") }

    val categories = listOf(
        Category("ALL COURSES"),
        Category("IT & SOFTWARE"),
        Category("MANAGEMENT"),
        Category("TEACHING AND EDUCATION"),
        Category("BUSINESS"),
        Category("HEALTH AND FITNESS"),
        Category("HEALTH & SAFETY"),
        Category("ENGINEERING & TECHNOLOGY"),
        Category("HEALTH AND SOCIAL CARE"),
        Category("QUALITY LICENCE SCHEME")
    )

    // Filtering logic: Combine Category and Search Query
    val filteredCourses = courses.filter { course ->
        val matchesCategory = selectedCategory == "ALL COURSES" || course.category == selectedCategory
        val matchesSearch = course.title.contains(searchQuery, ignoreCase = true) ||
                            course.description.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }.let {
        if (selectedCategory == "ALL COURSES") it else it.take(3)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                drawerContainerColor = Color.White
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigateToProfile() }.padding(16.dp)
                ) {
                    Icon(Icons.Default.AccountCircle, null, modifier = Modifier.size(64.dp), tint = StudyHubBlue)
                    Text(text = userEmail.split("@")[0], fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(text = "View Profile", color = Color.Gray, fontSize = 12.sp)
                }
                HorizontalDivider()

                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "ALL COURSES",
                        color = StudyHubOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth().clickable {
                            selectedCategory = "ALL COURSES"
                            scope.launch { drawerState.close() }
                        }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "MY COURSES",
                        color = StudyHubOrange,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth().clickable {
                            scope.launch { drawerState.close() }
                        }
                    )
                }

                Box(modifier = Modifier.fillMaxWidth().background(SidebarHeaderBlue).padding(16.dp)) {
                    Text("CATEGORIES", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                LazyColumn {
                    items(categories) { category ->
                        if (category.name != "ALL COURSES") {
                            NavigationDrawerItem(
                                label = {
                                    Text(category.name, color = StudyHubOrange, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                },
                                selected = selectedCategory == category.name,
                                onClick = {
                                    selectedCategory = category.name
                                    scope.launch { drawerState.close() }
                                },
                                shape = RoundedCornerShape(0.dp),
                                colors = NavigationDrawerItemDefaults.colors(
                                    unselectedContainerColor = Color.White,
                                    selectedContainerColor = BackgroundGray
                                )
                            )
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("STUDYHUB", fontWeight = FontWeight.Bold, color = StudyHubBlue) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        IconButton(onClick = { }) { Icon(Icons.Default.Notifications, null) }
                    }
                )
            },
            floatingActionButton = {
                AnimatedVisibility(visible = showScrollToTop, enter = fadeIn(), exit = fadeOut()) {
                    FloatingActionButton(
                        onClick = { scope.launch { listState.animateScrollToItem(0) } },
                        containerColor = StudyHubBlue,
                        contentColor = Color.White,
                        shape = CircleShape
                    ) {
                        Icon(Icons.Default.KeyboardArrowUp, "Top")
                    }
                }
            }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding).background(BackgroundGray)) {
                // Search Bar - NOW FUNCTIONAL
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search courses...", fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, null, tint = Color.Gray)
                            }
                        } else {
                            Icon(Icons.Default.Search, null, tint = Color.Gray)
                        }
                    },
                    shape = RoundedCornerShape(4.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = if(selectedCategory == "ALL COURSES") {
                                if (searchQuery.isEmpty()) "VIEWING ALL COURSES" else "SEARCH RESULTS FOR '$searchQuery'"
                            } else {
                                "TOP 3 COURSES IN $selectedCategory"
                            },
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    items(filteredCourses) { course ->
                        HorizontalCourseCard(
                            course = course,
                            onClick = { onViewCourse(course.id) }
                        )
                    }

                    if (filteredCourses.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("No courses found.", color = Color.Gray)
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}
