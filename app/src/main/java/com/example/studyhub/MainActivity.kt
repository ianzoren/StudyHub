package com.example.studyhub

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.studyhub.ui.theme.StudyHubTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.toObject
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

// Professional Colors matching studyhub.org.uk
val StudyHubBlue = Color(0xFF1A5276)
val StudyHubOrange = Color(0xFFFF5722)
val PriceOrange = Color(0xFFE67E22)
val StarYellow = Color(0xFFF1C40F)
val SidebarHeaderBlue = Color(0xFF1B2631)
val BackgroundGray = Color(0xFFF8F9F9)

// DAGDAG: Module Model
data class Module(val title: String = "", val content: String = "")

// Data models
data class Course(
    val id: String = "",
    val title: String = "",
    val imageUrl: String = "",
    val description: String = "",
    val oldPrice: String = "",
    val newPrice: String = "",
    val rating: Float = 0f,
    val students: Int = 0,
    val category: String = "",
    val overview: String = "",
    val learningOutcomes: List<String> = emptyList(),
    val modules: List<Module> = emptyList()
)

data class Category(val name: String)

// Generator Function para sa Modules - Ginagawang iba-iba base sa title at category
fun generateDefaultModules(courseTitle: String, category: String): List<Module> {
    val prefix = when(category) {
        "IT & SOFTWARE" -> "Technical"
        "MANAGEMENT" -> "Leadership"
        "TEACHING AND EDUCATION" -> "Pedagogical"
        "BUSINESS" -> "Corporate"
        "HEALTH AND FITNESS" -> "Wellness"
        "HEALTH & SAFETY" -> "Compliance"
        "ENGINEERING & TECHNOLOGY" -> "Structural"
        "HEALTH AND SOCIAL CARE" -> "Caregiving"
        else -> "Professional"
    }

    return (1..6).map { i ->
        val moduleTitle = when(i) {
            1 -> "Introduction to $courseTitle"
            2 -> "Core Principles of $category"
            3 -> "Advanced $prefix Strategies"
            4 -> "$courseTitle: Implementation & Best Practices"
            5 -> "Regulatory Framework in $category"
            else -> "Final Case Study: $courseTitle in Practice"
        }
        val moduleContent = "This module provides an in-depth look into $moduleTitle. It covers the essential methodologies required to master $courseTitle, specifically tailored for the $category industry. Students will explore $prefix applications and real-world scenarios to ensure complete competency in level $i standards."

        Module(moduleTitle, moduleContent)
    }
}

// Static fallback in case DB is empty
val sampleCourses = listOf(
    // IT & SOFTWARE
    Course("it1", "Python Programming for Beginners",
        "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?q=80&w=400",
        "Master Python from scratch with hands-on projects.", "£429", "£20", 4.7f, 5420, "IT & SOFTWARE",
        "This course covers the basics of Python programming, including data types, control flow, and functions.",
        listOf("Write Python scripts", "Understand OOP"),
        generateDefaultModules("Python Programming", "IT & SOFTWARE")),
    Course("it2", "Cyber Security Awareness Training",
        "https://images.unsplash.com/photo-1550751827-4bd374c3f58b?q=80&w=400",
        "Learn to protect yourself and your organization from cyber threats.", "£429", "£20", 4.9f, 2150, "IT & SOFTWARE",
        "Understand common cyber attacks and how to implement security best practices.",
        listOf("Identify phishing", "Secure networks"),
        generateDefaultModules("Cyber Security", "IT & SOFTWARE")),
    Course("it3", "SQL For Data Analytics & Database Development",
        "https://images.unsplash.com/photo-1544383835-bda2bc66a55d?q=80&w=400",
        "Master SQL for modern data analytics.", "£429", "£20", 4.8f, 1225, "IT & SOFTWARE",
        "Learn how to extract, manipulate, and analyze data using SQL.",
        listOf("Write complex queries", "Database design"),
        generateDefaultModules("SQL Data", "IT & SOFTWARE")),

    // MANAGEMENT
    Course("m1", "Facilities Management Diploma",
        "https://images.unsplash.com/photo-1497366216548-37526070297c?q=80&w=400",
        "Professional diploma in facilities management.", "£429", "£20", 4.6f, 1890, "MANAGEMENT",
        "Learn the essentials of managing physical facilities and operations.",
        listOf("Manage maintenance", "Strategic planning"),
        generateDefaultModules("Facilities Management", "MANAGEMENT")),
    Course("m2", "Project Management Professional (PMP)",
        "https://images.unsplash.com/photo-1531403001835-42a733075677?q=80&w=400",
        "Comprehensive guide to project management success.", "£429", "£20", 4.8f, 3200, "MANAGEMENT",
        "Prepare for PMP certification with real-world project scenarios.",
        listOf("Project lifecycle", "Risk management"),
        generateDefaultModules("Project Management", "MANAGEMENT")),
    Course("m3", "Change Management Specialist",
        "https://images.unsplash.com/photo-1519389950473-47ba0277781c?q=80&w=400",
        "Master the art of leading organizational change.", "£429", "£20", 4.7f, 1450, "MANAGEMENT",
        "Equip yourself with tools to manage and implement change effectively.",
        listOf("Lead transitions", "Stakeholder management"),
        generateDefaultModules("Change Management", "MANAGEMENT")),

    // TEACHING AND EDUCATION
    Course("edu1", "Level 3 Award in Education and Training (AET)",
        "https://images.unsplash.com/photo-1524178232363-1fb2b075b655?q=80&w=400",
        "Starting point for your career in teaching.", "£429", "£20", 4.9f, 2800, "TEACHING AND EDUCATION",
        "A nationally recognized qualification for aspiring teachers.",
        listOf("Lesson planning", "Assessment techniques"),
        generateDefaultModules("Education and Training", "TEACHING AND EDUCATION")),
    Course("edu2", "Special Educational Needs (SEN) Teaching",
        "https://images.unsplash.com/photo-1509062522246-3755977927d7?q=80&w=400",
        "Specialized training for SEN education professionals.", "£429", "£20", 4.8f, 1950, "TEACHING AND EDUCATION",
        "Learn to support children with diverse learning needs.",
        listOf("Understand SEN", "Inclusive teaching"),
        generateDefaultModules("SEN Teaching", "TEACHING AND EDUCATION")),
    Course("edu3", "Early Years Teacher Training",
        "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?q=80&w=400",
        "Kickstart your career in early childhood education.", "£429", "£20", 4.7f, 1600, "TEACHING AND EDUCATION",
        "Essential skills for educating young children in their formative years.",
        listOf("Child development", "Play-based learning"),
        generateDefaultModules("Early Years", "TEACHING AND EDUCATION")),

    // BUSINESS
    Course("biz1", "Business Administration Level 3",
        "https://images.unsplash.com/photo-1454165833767-02654e565883?q=80&w=400",
        "Core skills for business administration professionals.", "£429", "£20", 4.6f, 2300, "BUSINESS",
        "Comprehensive training on office management and business operations.",
        listOf("Office productivity", "Communication skills"),
        generateDefaultModules("Business Admin", "BUSINESS")),
    Course("biz2", "Digital Marketing Strategy",
        "https://images.unsplash.com/photo-1460925895917-afdab827c52f?q=80&w=400",
        "Grow your business with effective digital marketing.", "£429", "£20", 4.8f, 3500, "BUSINESS",
        "Learn SEO, Social Media, and Content Marketing strategies.",
        listOf("Drive traffic", "Lead generation"),
        generateDefaultModules("Digital Marketing", "BUSINESS")),
    Course("biz3", "HR Management and Leadership",
        "https://images.unsplash.com/photo-1521737604893-d14cc237f11d?q=80&w=400",
        "Master human resource management and leadership.", "£429", "£20", 4.7f, 1750, "BUSINESS",
        "Understand the role of HR in organizational success.",
        listOf("Recruitment", "Employee relations"),
        generateDefaultModules("HR Management", "BUSINESS")),

    // HEALTH AND FITNESS
    Course("fit1", "Beauty Therapy Diploma: Skincare & Massage",
        "https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?q=80&w=400",
        "CPD certified course for beauty professionals.", "£429", "£20", 4.8f, 3125, "HEALTH AND FITNESS",
        "Advanced skincare and massage techniques for professionals.",
        listOf("Understand skin anatomy", "Master massage"),
        generateDefaultModules("Beauty Therapy", "HEALTH AND FITNESS")),
    Course("fit2", "Personal Trainer and Fitness Instructor",
        "https://images.unsplash.com/photo-1571019613454-1cb2f99b2d8b?q=80&w=400",
        "Launch your career as a certified fitness professional.", "£429", "£20", 4.9f, 2100, "HEALTH AND FITNESS",
        "Comprehensive training in exercise science and personal training.",
        listOf("Design workouts", "Client motivation"),
        generateDefaultModules("Personal Trainer", "HEALTH AND FITNESS")),
    Course("fit3", "Nutrition and Dietetics Diploma",
        "https://images.unsplash.com/photo-1490818387583-1baba5e638af?q=80&w=400",
        "Expert guide to healthy living and nutrition.", "£429", "£20", 4.7f, 1800, "HEALTH AND FITNESS",
        "Learn the science of nutrition and its impact on health.",
        listOf("Meal planning", "Health assessment"),
        generateDefaultModules("Nutrition", "HEALTH AND FITNESS")),

    // HEALTH & SAFETY
    Course("safe1", "Health and Safety Executive (HSE) Training",
        "https://images.unsplash.com/photo-1584432810601-6c7f27d2362b?q=80&w=400",
        "Essential health and safety training for workplace.", "£429", "£20", 4.9f, 2500, "HEALTH & SAFETY",
        "Master the regulations and practices of workplace health and safety.",
        listOf("Identify hazards", "Safety compliance"),
        generateDefaultModules("HSE Training", "HEALTH & SAFETY")),
    Course("safe2", "Fire Safety Awareness",
        "https://images.unsplash.com/photo-1504194104404-433180773017?q=80&w=400",
        "Prevent fires and save lives with fire safety knowledge.", "£429", "£20", 4.8f, 1500, "HEALTH & SAFETY",
        "Understand fire risks and emergency evacuation procedures.",
        listOf("Fire prevention", "Emergency response"),
        generateDefaultModules("Fire Safety", "HEALTH & SAFETY")),
    Course("safe3", "COSHH Risk Assessment",
        "https://images.unsplash.com/photo-1530210124550-912dc1381cb8?q=80&w=400",
        "Manage hazardous substances safely in the workplace.", "£429", "£20", 4.7f, 1200, "HEALTH & SAFETY",
        "Learn how to conduct COSHH assessments effectively.",
        listOf("Identify substances", "Control measures"),
        generateDefaultModules("COSHH", "HEALTH & SAFETY")),

    // ENGINEERING & TECHNOLOGY
    Course("eng1", "Basic Electrical Engineering",
        "https://images.unsplash.com/photo-1498084393753-b411b2d26b34?q=80&w=400",
        "Fundamentals of electrical systems and engineering.", "£429", "£20", 4.6f, 1400, "ENGINEERING & TECHNOLOGY",
        "Introduction to circuits, power systems, and electrical design.",
        listOf("Circuit analysis", "Electrical safety"),
        generateDefaultModules("Electrical Engineering", "ENGINEERING & TECHNOLOGY")),
    Course("eng2", "Civil Engineering Fundamentals",
        "https://images.unsplash.com/photo-1541888946425-d81bb19480c5?q=80&w=400",
        "Introduction to civil engineering principles.", "£429", "£20", 4.7f, 1100, "ENGINEERING & TECHNOLOGY",
        "Learn about structures, transportation, and urban planning.",
        listOf("Structural design", "Project planning"),
        generateDefaultModules("Civil Engineering", "ENGINEERING & TECHNOLOGY")),
    Course("eng3", "Renewable Energy Systems",
        "https://images.unsplash.com/photo-1509391366360-fe5bb60213ad?q=80&w=400",
        "Explore the future of sustainable energy technology.", "£429", "£20", 4.8f, 1600, "ENGINEERING & TECHNOLOGY",
        "Master solar, wind, and other renewable energy solutions.",
        listOf("Solar power", "Sustainability"),
        generateDefaultModules("Renewable Energy", "ENGINEERING & TECHNOLOGY")),

    // HEALTH AND SOCIAL CARE
    Course("care1", "Adult Nursing and Social Care",
        "https://images.unsplash.com/photo-1516549655169-df83a0774514?q=80&w=400",
        "Core training for nursing and social care professionals.", "£429", "£20", 4.8f, 2200, "HEALTH AND SOCIAL CARE",
        "Essential skills for providing quality care to adults.",
        listOf("Patient care", "Social welfare"),
        generateDefaultModules("Adult Nursing", "HEALTH AND SOCIAL CARE")),
    Course("care2", "Mental Health Awareness",
        "https://images.unsplash.com/photo-1527137342181-19aab11a8ee8?q=80&w=400",
        "Support mental health and wellbeing in the community.", "£429", "£20", 4.9f, 3000, "HEALTH AND SOCIAL CARE",
        "Learn to identify mental health issues and offer support.",
        listOf("Support strategies", "Empathy skills"),
        generateDefaultModules("Mental Health", "HEALTH AND SOCIAL CARE")),
    Course("care3", "Safeguarding Vulnerable Adults",
        "https://images.unsplash.com/photo-1576091160550-2173dba999ef?q=80&w=400",
        "Essential training for protecting vulnerable adults.", "£429", "£20", 4.7f, 1850, "HEALTH AND SOCIAL CARE",
        "Understand your responsibilities in safeguarding practices.",
        listOf("Detect abuse", "Legal framework"),
        generateDefaultModules("Safeguarding", "HEALTH AND SOCIAL CARE")),

    // QUALITY LICENCE SCHEME
    Course("qls1", "QLS Level 4 Event Management",
        "https://images.unsplash.com/photo-1511578314322-379afb476865?q=80&w=400",
        "Master event planning with QLS certification.", "£429", "£20", 4.8f, 1300, "QUALITY LICENCE SCHEME",
        "Professional training for planning and executing events.",
        listOf("Event logistics", "Client management"),
        generateDefaultModules("Event Management", "QUALITY LICENCE SCHEME")),
    Course("qls2", "QLS Level 3 Interior Design",
        "https://images.unsplash.com/photo-1616489953149-80894e63777c?q=80&w=400",
        "Discover your creativity with QLS Interior Design.", "£429", "£20", 4.7f, 1550, "QUALITY LICENCE SCHEME",
        "Learn the principles of color, space, and style in design.",
        listOf("Space planning", "Style selection"),
        generateDefaultModules("Interior Design", "QUALITY LICENCE SCHEME")),
    Course("qls3", "QLS Level 5 Professional Photography",
        "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?q=80&w=400",
        "Advanced photography skills with QLS recognition.", "£429", "£20", 4.9f, 1100, "QUALITY LICENCE SCHEME",
        "Master the technical and creative aspects of professional photography.",
        listOf("Studio lighting", "Post-processing"),
        generateDefaultModules("Photography", "QUALITY LICENCE SCHEME"))
)

// Navigation Routes
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object SignUp : Screen("sign_up")
    data object Home : Screen("home")
    data object Profile : Screen("profile")
    data object CourseDetail : Screen("course_detail/{courseId}") {
        fun createRoute(courseId: String) = "course_detail/$courseId"
    }
    data object CourseContent : Screen("course_content/{courseId}") {
        fun createRoute(courseId: String) = "course_content/$courseId"
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { FirebaseApp.initializeApp(this) } catch (_: Exception) {}
        enableEdgeToEdge()
        setContent {
            StudyHubTheme {
                StudyHubApp()
            }
        }
    }
}

@Composable
fun StudyHubApp() {
    val navController = rememberNavController()
    val auth = remember { try { FirebaseAuth.getInstance() } catch (_: Exception) { null } }
    var sessionEmail by remember { mutableStateOf(auth?.currentUser?.email ?: "") }

    val startDestination = if (auth?.currentUser != null) Screen.Home.route else Screen.Login.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                auth = auth,
                onLoginSuccess = { email ->
                    sessionEmail = email
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) }
            )
        }
        composable(Screen.SignUp.route) {
            SignUpScreen(
                auth = auth,
                onSignUpSuccess = { email ->
                    auth?.signOut()
                    sessionEmail = email
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Home.route) {
            val displayEmail = sessionEmail.ifBlank { "DemoUser@studyhub.com" }
            HomeScreen(
                userEmail = displayEmail,
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onViewCourse = { courseId -> navController.navigate(Screen.CourseDetail.createRoute(courseId)) }
            )
        }
        composable(Screen.Profile.route) {
            val displayEmail = sessionEmail.ifBlank { "DemoUser@studyhub.com" }
            ProfileScreen(
                userEmail = displayEmail,
                onLogout = {
                    auth?.signOut()
                    sessionEmail = ""
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Screen.CourseDetail.route,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
            CourseDetailScreen(courseId, auth, onBack = { navController.popBackStack() }, onEnrolled = {
                navController.navigate(Screen.CourseContent.createRoute(courseId))
            })
        }
        composable(
            route = Screen.CourseContent.route,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
            CourseContentScreen(courseId, onBack = { navController.popBackStack() })
        }
    }
}

// -------------------- HOME SCREEN --------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(userEmail: String, onNavigateToProfile: () -> Unit, onViewCourse: (String) -> Unit) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val showScrollToTop by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }

    var selectedCategory by remember { mutableStateOf("ALL COURSES") }
    var searchQuery by remember { mutableStateOf("") }
    
    // DB Integration
    val db = FirebaseFirestore.getInstance()
    var coursesFromDb by remember { mutableStateOf<List<Course>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            // Force Sync para sa 27 courses
            sampleCourses.forEach { course ->
                db.collection("courses").document(course.id).set(course)
            }
            
            val snapshot = db.collection("courses").get().await()
            coursesFromDb = snapshot.documents.mapNotNull { it.toObject<Course>() }
        } catch (e: Exception) {
            Log.e("Firestore", "Error fetching courses: ${e.message}")
            coursesFromDb = sampleCourses // Fallback
        } finally {
            isLoading = false
        }
    }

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

    val filteredCourses = coursesFromDb.filter { course ->
        val matchesCategory = selectedCategory == "ALL COURSES" || course.category == selectedCategory
        val matchesSearch = course.title.contains(searchQuery, ignoreCase = true) ||
                            course.description.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToProfile() }
                        .padding(16.dp)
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedCategory = "ALL COURSES"
                                scope.launch { drawerState.close() }
                            }
                    )
                }

                Box(modifier = Modifier
                    .fillMaxWidth()
                    .background(SidebarHeaderBlue)
                    .padding(16.dp)) {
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
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(BackgroundGray)) {
                
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search courses...", fontSize = 14.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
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

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = StudyHubBlue)
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                text = if(selectedCategory == "ALL COURSES") "VIEWING ALL COURSES" else "COURSES IN $selectedCategory",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        items(filteredCourses) { course ->
                            HorizontalCourseCard(course = course, onClick = { onViewCourse(course.id) })
                        }

                        if (filteredCourses.isEmpty()) {
                            item {
                                Box(modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp), contentAlignment = Alignment.Center) {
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
}

@Composable
fun HorizontalCourseCard(course: Course, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(modifier = Modifier
            .padding(12.dp)
            .height(IntrinsicSize.Min)) {
            AsyncImage(
                model = course.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)) {
                Text(text = course.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(text = course.description, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                Spacer(modifier = Modifier.weight(1f))
                Text("View Details", color = StudyHubOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------- SIGN UP SCREEN --------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(auth: FirebaseAuth?, onSignUpSuccess: (String) -> Unit, onNavigateToLogin: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Sign Up", fontWeight = FontWeight.Bold, color = StudyHubBlue) },
                navigationIcon = {
                    IconButton(onClick = onNavigateToLogin) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Login")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(24.dp))
            if (isLoading) CircularProgressIndicator(color = StudyHubBlue) else {
                Button(onClick = {
                    isLoading = true
                    auth?.createUserWithEmailAndPassword(email.trim(), password.trim())?.addOnCompleteListener { task ->
                        isLoading = false
                        if (task.isSuccessful) onSignUpSuccess(email) else Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("Complete Sign Up")
                }
            }
        }
    }
}

// -------------------- PROFILE SCREEN --------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(userEmail: String, onLogout: () -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Profile", fontWeight = FontWeight.Bold) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } })
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(120.dp).clip(CircleShape).background(StudyHubBlue.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, modifier = Modifier.size(60.dp), tint = StudyHubBlue)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(userEmail, style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
            Spacer(modifier = Modifier.height(40.dp))
            Button(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) {
                Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------- LOGIN SCREEN --------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(auth: FirebaseAuth?, onLoginSuccess: (String) -> Unit, onNavigateToSignUp: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.School, null, tint = StudyHubBlue, modifier = Modifier.size(80.dp))
        Text("StudyHub", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = StudyHubBlue)
        Spacer(modifier = Modifier.height(32.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(24.dp))
        if (isLoading) CircularProgressIndicator(color = StudyHubBlue) else {
            Button(onClick = {
                if (auth == null) onLoginSuccess(email) else {
                    isLoading = true
                    auth.signInWithEmailAndPassword(email.trim(), password.trim()).addOnCompleteListener { task ->
                        isLoading = false
                        if (task.isSuccessful) onLoginSuccess(email) else Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                Text("Login")
            }
            TextButton(onClick = onNavigateToSignUp) { Text("Don't have an account? Sign Up") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(courseId: String, auth: FirebaseAuth?, onBack: () -> Unit, onEnrolled: () -> Unit) {
    var course by remember { mutableStateOf<Course?>(null) }
    val db = FirebaseFirestore.getInstance()
    
    LaunchedEffect(courseId) {
        val doc = db.collection("courses").document(courseId).get().await()
        course = doc.toObject<Course>()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Course Information") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } })
        }
    ) { padding ->
        course?.let { c ->
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
                AsyncImage(model = c.imageUrl, contentDescription = null, modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = c.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = StudyHubBlue)
                Text(text = c.overview, modifier = Modifier.padding(vertical = 16.dp))
                Button(onClick = {
                    val uid = auth?.currentUser?.uid ?: "DemoUser"
                    db.collection("enrollments").add(mapOf("userId" to uid, "courseId" to c.id, "timestamp" to com.google.firebase.Timestamp.now()))
                    onEnrolled()
                }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    Text("Enroll Now", fontWeight = FontWeight.Bold)
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    }
}

// -------------------- COURSE CONTENT SCREEN (MODULES) --------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseContentScreen(courseId: String, onBack: () -> Unit) {
    var course by remember { mutableStateOf<Course?>(null) }
    val db = FirebaseFirestore.getInstance()

    LaunchedEffect(courseId) {
        val doc = db.collection("courses").document(courseId).get().await()
        course = doc.toObject<Course>()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Course Study", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { padding ->
        course?.let { c ->
            Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState())) {
                Text(text = c.title, style = MaterialTheme.typography.headlineSmall, color = StudyHubBlue, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(text = "Learning Outcomes", fontWeight = FontWeight.Bold, color = StudyHubOrange)
                c.learningOutcomes.forEach { outcome ->
                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                        Icon(Icons.Default.Check, null, tint = StudyHubOrange, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = outcome, fontSize = 14.sp)
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                Text(text = "Course Modules", fontWeight = FontWeight.Bold, color = StudyHubBlue, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(8.dp))
                
                c.modules.forEach { module ->
                    ExpandableModuleItem(module)
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back to Dashboard") }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    }
}

@Composable
fun ExpandableModuleItem(module: Module) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { expanded = !expanded }
            .animateContentSize(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = StudyHubBlue
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = module.title,
                    fontWeight = FontWeight.Bold,
                    color = StudyHubBlue,
                    modifier = Modifier.weight(1f)
                )
            }
            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = module.content, fontSize = 14.sp, color = Color.DarkGray)
            }
        }
    }
}
