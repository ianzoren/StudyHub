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
import kotlinx.coroutines.launch

// Professional Colors matching studyhub.org.uk
val StudyHubBlue = Color(0xFF1A5276)
val StudyHubOrange = Color(0xFFFF5722)
val PriceOrange = Color(0xFFE67E22)
val StarYellow = Color(0xFFF1C40F)
val SidebarHeaderBlue = Color(0xFF1B2631)
val BackgroundGray = Color(0xFFF8F9F9)

// DAGDAG: Module Model
data class Module(val title: String, val content: String)

// Data models
data class Course(
    val id: String,
    val title: String,
    val imageUrl: String,
    val description: String,
    val oldPrice: String,
    val newPrice: String,
    val rating: Float,
    val students: Int,
    val category: String,
    val overview: String = "",
    val learningOutcomes: List<String> = emptyList(),
    // DAGDAG: modules field
    val modules: List<Module> = emptyList()
)

data class Category(val name: String)

// DAGDAG: Generator Function para sa Modules
fun generateDefaultModules(courseTitle: String): List<Module> {
    return (1..8).map { i ->
        Module("Module $i: Core Essentials", "This comprehensive module provides specialized training for $courseTitle focusing on level $i requirements. It includes interactive lessons, practical exercises, and assessments to ensure professional mastery.")
    }
}

// Shared Course List for Detail Lookup
val sampleCourses = listOf(
    // HEALTH AND FITNESS
    Course("1", "Beauty Therapy Diploma: Skincare & Massage Level 7",
        "https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?q=80&w=400",
        "CPD certified course for beauty professionals.", "£429", "£20", 4.8f, 3125, "HEALTH AND FITNESS",
        "This level 7 diploma offers an in-depth exploration of advanced skincare and massage techniques. You will learn about skin anatomy, facial treatments, and the art of professional massage to provide high-quality therapy services.",
        listOf("Understand skin anatomy and types", "Master advanced massage techniques", "Learn about essential oils and aromatherapy", "Develop professional salon ethics"),
        generateDefaultModules("Beauty Therapy")),

    Course("2", "Massage Therapy: Aromatherapy & Reflexology",
        "https://images.unsplash.com/photo-1544161515-4ae6ce6db874?q=80&w=400",
        "Deep dive into therapeutic massage.", "£429", "£20", 4.9f, 1200, "HEALTH AND FITNESS",
        "Gain specialized knowledge in aromatherapy and reflexology. This course covers how to use essential oils for healing and how to apply pressure to reflex points on the feet and hands to improve overall health.",
        listOf("Learn lymphatic drainage methods", "Identify reflexology points", "Practice safe aromatherapy application", "Enhance client relaxation techniques"),
        generateDefaultModules("Massage Therapy")),

    Course("10", "Fitness Instructor & Personal Training",
        "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?q=80&w=400",
        "Become a certified fitness coach.", "£429", "£20", 4.5f, 500, "HEALTH AND FITNESS",
        "Start your career in the fitness industry. This course provides the foundational knowledge required to design effective exercise programs and provide nutritional guidance to clients of all levels.",
        listOf("Master exercise physiology", "Create customized nutrition plans", "Conduct fitness assessments", "Learn safe gym instruction"),
        generateDefaultModules("Fitness Instructor")),

    // IT & SOFTWARE
    Course("6", "SQL For Data Analytics & Database Development",
        "https://images.unsplash.com/photo-1544383835-bda2bc66a55d?q=80&w=400",
        "Master SQL for modern data analytics.", "£429", "£20", 4.8f, 1225, "IT & SOFTWARE",
        "Data is the new oil. Learn how to extract, manipulate, and analyze data using SQL. This course covers everything from basic queries to complex database design and optimization.",
        listOf("Write complex SQL queries", "Understand database design principles", "Perform data analysis with real-world sets", "Master Joins and Subqueries"),
        generateDefaultModules("SQL Data")),

    Course("9", "Cyber Security Training Level 3",
        "https://images.unsplash.com/photo-1550751827-4bd374c3f58b?q=80&w=400",
        "Secure systems from online threats.", "£429", "£20", 4.7f, 890, "IT & SOFTWARE",
        "Protect digital assets and infrastructures. This course introduces the core concepts of cybersecurity, including network defense, ethical hacking, and risk management strategies.",
        listOf("Identify network security vulnerabilities", "Understand cryptography basics", "Learn ethical hacking concepts", "Develop security protocols"),
        generateDefaultModules("Cyber Security")),

    Course("11", "Python Programming for Beginners",
        "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?q=80&w=400",
        "Start your coding journey with Python.", "£429", "£20", 4.9f, 2500, "IT & SOFTWARE",
        "Python is the most versatile language today. This beginner-friendly course teaches you the syntax, logic, and libraries needed to build automation scripts and basic applications.",
        listOf("Master Python syntax", "Work with data structures", "Learn Object-oriented programming", "Use Python for automation"),
        generateDefaultModules("Python Programming")),

    // MANAGEMENT
    Course("7", "Project Management Basic to Advanced",
        "https://images.unsplash.com/photo-1531403009284-440f080d1e12?q=80&w=400",
        "Complete project management roadmap.", "£429", "£20", 4.6f, 540, "MANAGEMENT",
        "Become an effective project leader. Learn the methodologies used by professionals worldwide to deliver projects on time and within budget, from initiation to closure.",
        listOf("Define clear project scopes", "Create realistic schedules", "Perform risk management", "Lead diverse project teams"),
        generateDefaultModules("Project Management")),

    Course("12", "Operations Management Level 5",
        "https://images.unsplash.com/photo-1454165833767-027ff33027b4?q=80&w=400",
        "Master supply chain and operations.", "£429", "£20", 4.4f, 300, "MANAGEMENT",
        "Optimize business processes for maximum efficiency. This level 5 course covers supply chain management, quality control, and strategic planning for large-scale operations.",
        listOf("Implement process improvements", "Master quality control techniques", "Optimize resource allocation", "Understand supply chain logistics"),
        generateDefaultModules("Operations")),

    Course("13", "Leadership & Team Management",
        "https://images.unsplash.com/photo-1519389950473-47ba0277781c?q=80&w=400",
        "Lead teams effectively.", "£429", "£20", 4.8f, 750, "MANAGEMENT",
        "Great leaders are made, not born. Develop your emotional intelligence, communication skills, and conflict resolution abilities to manage and inspire high-performing teams.",
        listOf("Master conflict resolution", "Apply motivation techniques", "Develop strategic vision", "Improve team communication"),
        generateDefaultModules("Leadership")),

    // TEACHING AND EDUCATION
    Course("8", "Advanced Teaching Assistant Diploma",
        "https://images.unsplash.com/photo-1524178232363-1fb2b075b655?q=80&w=400",
        "Empower students through better teaching.", "£429", "£20", 4.9f, 210, "TEACHING AND EDUCATION",
        "Support students effectively in the classroom. This diploma covers advanced strategies for assisting teachers, supporting individual learning needs, and managing classroom behavior.",
        listOf("Understand various learning styles", "Support classroom management", "Identify special education needs (SEN)", "Develop student engagement activities"),
        generateDefaultModules("Teaching Assistant")),

    Course("14", "Early Years Foundation Stage (EYFS)",
        "https://images.unsplash.com/photo-1503676260728-1c00da094a0b?q=80&w=400",
        "Early childhood education training.", "£429", "£20", 4.7f, 400, "TEACHING AND EDUCATION",
        "Learn the statutory framework for early years development. This course focuses on child development stages, learning through play, and ensuring a safe environment for young children.",
        listOf("Master child development stages", "Ensure safe learning environments", "Encourage learning through play", "Understand EYFS requirements"),
        generateDefaultModules("EYFS")),

    Course("15", "SEN Teaching Assistant",
        "https://images.unsplash.com/photo-1544717297-fa154daaf762?q=80&w=400",
        "Special Educational Needs support.", "£429", "£20", 4.6f, 320, "TEACHING AND EDUCATION",
        "Specialize in supporting students with disabilities or learning difficulties. Learn how to adapt lessons, provide emotional support, and create inclusive educational environments.",
        listOf("Implement inclusion strategies", "Support communication needs", "Manage behavioral challenges", "Adapt curriculum for SEN"),
        generateDefaultModules("SEN Teaching")),

    // BUSINESS
    Course("5", "Interpreter Diploma Level 3",
        "https://images.unsplash.com/photo-1521791136064-7986c2923216?q=80&w=400",
        "Learn professional interpreting skills.", "£429", "£20", 5f, 302, "BUSINESS",
        "Bridge the communication gap between languages. This level 3 diploma teaches professional interpreting techniques, code of ethics, and sector-specific terminology for business and legal environments.",
        listOf("Master consecutive interpreting", "Follow professional ethics", "Use technical business terminology", "Improve listening and memory skills"),
        generateDefaultModules("Interpreter")),

    Course("16", "Digital Marketing Strategy",
        "https://images.unsplash.com/photo-1460925895917-afdab827c52f?q=80&w=400",
        "Grow businesses online.", "£429", "£20", 4.8f, 1100, "BUSINESS",
        "Dominate the online marketplace. Learn how to create comprehensive digital marketing strategies using SEO, social media, email marketing, and paid advertising to drive business growth.",
        listOf("Optimize for SEO", "Create effective content strategies", "Manage social media ads", "Analyze marketing data"),
        generateDefaultModules("Digital Marketing")),

    Course("17", "Business Analyst Certification",
        "https://images.unsplash.com/photo-1507679799987-c73779587ccf?q=80&w=400",
        "Analyze business data for growth.", "£429", "£20", 4.5f, 600, "BUSINESS",
        "Become the link between IT and business. Learn how to analyze data to identify business needs, propose solutions, and improve processes through data-driven insights.",
        listOf("Apply data visualization tools", "Gather project requirements", "Analyze business processes", "Facilitate stakeholder meetings"),
        generateDefaultModules("Business Analyst")),

    // HEALTH & SAFETY
    Course("18", "Workplace Health and Safety Level 2",
        "https://images.unsplash.com/photo-1581092918056-0c4c3acd3789?q=80&w=400",
        "Safety standards for workplaces.", "£429", "£20", 4.7f, 1500, "HEALTH & SAFETY",
        "Ensure a safe working environment. This course covers the legal responsibilities of employers and employees, hazard identification, and risk assessment protocols.",
        listOf("Identify workplace hazards", "Perform risk assessments", "Understand safety regulations", "Implement emergency plans"),
        generateDefaultModules("Workplace Safety")),

    Course("19", "Fire Safety & Fire Marshal Training",
        "https://images.unsplash.com/photo-1599700403969-f77b3aa74837?q=80&w=400",
        "Prevent and manage fire risks.", "£429", "£20", 4.9f, 2000, "HEALTH & SAFETY",
        "Become a designated fire marshal. Learn how to prevent fires, manage evacuation procedures, and use fire safety equipment correctly to protect lives and property.",
        listOf("Identify fire risks", "Lead evacuation procedures", "Operate fire extinguishers", "Create fire safety reports"),
        generateDefaultModules("Fire Safety")),

    Course("20", "First Aid at Work",
        "https://images.unsplash.com/photo-1516549655169-df83a0774514?q=80&w=400",
        "Essential first aid skills.", "£429", "£20", 4.8f, 3000, "HEALTH & SAFETY",
        "Be prepared for any medical emergency. This comprehensive course teaches life-saving skills including CPR, wound care, and managing unconscious patients until professional help arrives.",
        listOf("Perform basic CPR", "Manage minor and major wounds", "Identify signs of shock", "Handle work-related injuries"),
        generateDefaultModules("First Aid")),

    // ENGINEERING & TECHNOLOGY
    Course("4", "Level 3 Heating, Ventilation & Air Conditioning (HVAC)",
        "https://images.unsplash.com/photo-1581094288338-2314dddb7ecb?q=80&w=400",
        "Professional HVAC training.", "£429", "£20", 4.5f, 52, "ENGINEERING & TECHNOLOGY",
        "Master the systems that control indoor environments. Learn about the installation, maintenance, and repair of heating, cooling, and ventilation systems for residential and commercial use.",
        listOf("Understand refrigeration cycles", "Learn HVAC system maintenance", "Master safety protocols", "Identify system malfunctions"),
        generateDefaultModules("HVAC")),

    Course("21", "Electrical Engineering Level 3",
        "https://images.unsplash.com/photo-1517077304055-6e89abf09801?q=80&w=400",
        "Fundamentals of electrical systems.", "£429", "£20", 4.6f, 120, "ENGINEERING & TECHNOLOGY",
        "Explore the principles of electricity. This course covers circuit analysis, power generation, and distribution systems, preparing you for a career in electrical engineering.",
        listOf("Analyze electrical circuits", "Understand power distribution", "Follow electrical safety standards", "Work with electrical diagrams"),
        generateDefaultModules("Electrical")),

    Course("22", "Civil Engineering Principles",
        "https://images.unsplash.com/photo-1503387762-592dea58ef23?q=80&w=400",
        "Infrastructure and design basics.", "£429", "£20", 4.4f, 80, "ENGINEERING & TECHNOLOGY",
        "Design the world around you. This course introduces the fundamental principles of structural mechanics, building materials, and surveying used in infrastructure projects.",
        listOf("Master structural mechanics", "Identify building materials", "Learn surveying basics", "Understand civil design logic"),
        generateDefaultModules("Civil Engineering")),

    // HEALTH AND SOCIAL CARE
    Course("3", "Counselling & Therapy Skills",
        "https://images.unsplash.com/photo-1573497019940-1c28c88b4f3e?q=80&w=400",
        "Professional counselling techniques.", "£429", "£20", 4.7f, 850, "HEALTH AND SOCIAL CARE",
        "Develop the skills to support people through difficult times. This course teaches the psychological foundations of therapy and practical communication techniques for effective counselling.",
        listOf("Develop active listening skills", "Understand psychological theories", "Build therapeutic relationships", "Manage client confidentiality"),
        generateDefaultModules("Counselling")),

    Course("23", "Social Care Level 3 Certificate",
        "https://images.unsplash.com/photo-1576765608535-5f04d1e3f289?q=80&w=400",
        "Caring for the community.", "£429", "£20", 4.8f, 450, "HEALTH AND SOCIAL CARE",
        "Make a difference in the lives of vulnerable adults and children. Learn how to provide person-centered care, ensure safeguarding, and communicate effectively in a care setting.",
        listOf("Master communication in care", "Identify safeguarding needs", "Provide person-centered support", "Understand social care laws"),
        generateDefaultModules("Social Care")),

    Course("24", "Mental Health Awareness",
        "https://images.unsplash.com/photo-1527137342181-19aab11a8ee8?q=80&w=400",
        "Support mental well-being.", "£429", "£20", 4.9f, 900, "HEALTH AND SOCIAL CARE",
        "Promote mental health understanding. This course covers various mental health disorders, how to recognize symptoms, and strategies for supporting individuals in crisis.",
        listOf("Understand mental disorders", "Reduce mental health stigma", "Apply support strategies", "Improve emotional well-being"),
        generateDefaultModules("Mental Health")),

    // QUALITY LICENCE SCHEME
    Course("25", "QLS Level 5 Diploma in Human Resources",
        "https://images.unsplash.com/photo-1521791136064-7986c2923216?q=80&w=400",
        "HR management according to QLS.", "£429", "£20", 4.7f, 100, "QUALITY LICENCE SCHEME",
        "Manage people strategically. This QLS endorsed diploma covers employee relations, recruitment planning, and performance management to help you excel in HR leadership.",
        listOf("Manage employee relations", "Plan effective recruitment", "Implement performance management", "Understand HR legal frameworks"),
        generateDefaultModules("Human Resources")),

    Course("26", "QLS Level 4 Office Administration",
        "https://images.unsplash.com/photo-1497215728101-856f4ea42174?q=80&w=400",
        "Professional office management.", "£429", "£20", 4.6f, 150, "QUALITY LICENCE SCHEME",
        "Run an efficient office. Master the administrative skills required for high-level office management, including data management, communication, and meeting organization.",
        listOf("Communicate effectively in business", "Manage office data systems", "Organize professional meetings", "Improve administrative efficiency"),
        generateDefaultModules("Office Admin")),

    Course("27", "QLS Level 3 Customer Service",
        "https://images.unsplash.com/photo-1534536281715-e28d76689b4d?q=80&w=400",
        "Deliver excellence in care.", "£429", "£20", 4.8f, 200, "QUALITY LICENCE SCHEME",
        "Provide world-class customer service. Learn how to handle complaints, build client loyalty, and communicate effectively to enhance the reputation of any business.",
        listOf("Improve communication skills", "Handle difficult complaints", "Build long-term client loyalty", "Understand customer psychology"),
        generateDefaultModules("Customer Service"))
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
    data object LearningOutcomes : Screen("learning_outcomes/{courseId}") {
        fun createRoute(courseId: String) = "learning_outcomes/$courseId"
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
                navController.navigate(Screen.LearningOutcomes.createRoute(courseId))
            })
        }
        composable(
            route = Screen.LearningOutcomes.route,
            arguments = listOf(navArgument("courseId") { type = NavType.StringType })
        ) { backStackEntry ->
            val courseId = backStackEntry.arguments?.getString("courseId") ?: ""
            LearningOutcomesScreen(courseId, onBack = { navController.popBackStack() })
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
    val filteredCourses = sampleCourses.filter { course ->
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
                        HorizontalCourseCard(course = course, onClick = { onViewCourse(course.id) })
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

@Composable
fun HorizontalCourseCard(course: Course, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp).height(IntrinsicSize.Min)) {
            AsyncImage(
                model = course.imageUrl,
                contentDescription = null,
                modifier = Modifier.size(100.dp).clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(text = course.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(text = course.description, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))

                Spacer(modifier = Modifier.weight(1f))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.People, null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                    Text(" ${course.students} Students", fontSize = 11.sp, color = Color.Gray)
                }
            }

            Column(horizontalAlignment = Alignment.End, modifier = Modifier.width(90.dp)) {
                Text(text = course.oldPrice, fontSize = 12.sp, color = Color.LightGray, textDecoration = TextDecoration.LineThrough)
                Text(text = course.newPrice, fontSize = 18.sp, color = StudyHubOrange, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth().height(32.dp),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, StudyHubOrange)
                ) {
                    Text("View Course", fontSize = 10.sp, color = StudyHubOrange)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { },
                    modifier = Modifier.fillMaxWidth().height(32.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StudyHubOrange),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text("Add to Cart", fontSize = 10.sp, color = Color.White)
                }
            }
        }
    }
}

// -------------------- SIGN UP SCREEN --------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignUpScreen(auth: FirebaseAuth?, onSignUpSuccess: (String) -> Unit, onNavigateToLogin: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("ACCOUNT DETAILS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                SignUpField(label = "Username (required)", value = username, onValueChange = { username = it })
                SignUpField(label = "Email Address (required)", value = email, onValueChange = { email = it }, keyboardType = KeyboardType.Email)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        SignUpField(label = "Choose a Password", value = password, onValueChange = { password = it }, isPassword = true)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        SignUpField(label = "Confirm Password", value = confirmPassword, onValueChange = { confirmPassword = it }, isPassword = true)
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text("PROFILE DETAILS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(16.dp))
                SignUpField(label = "Your Full Name (required)", value = fullName, onValueChange = { fullName = it })
                SignUpField(label = "Location", value = location, onValueChange = { location = it })
                SignUpField(label = "Phone", value = phone, onValueChange = { phone = it }, keyboardType = KeyboardType.Phone)
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = StudyHubBlue)
                    }
                } else {
                    Button(
                        onClick = {
                            if (password != confirmPassword) {
                                Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                                return@Button
                            }
                            if (username.isBlank() || email.isBlank() || fullName.isBlank()) {
                                Toast.makeText(context, "Please fill required fields", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            Log.d("SignUp", "Creating account for $username ($fullName) at $location, phone: $phone")

                            if (auth == null) {
                                onSignUpSuccess(email)
                            } else {
                                isLoading = true
                                auth.createUserWithEmailAndPassword(email.trim(), password.trim())
                                    .addOnCompleteListener { task ->
                                        isLoading = false
                                        if (task.isSuccessful) {
                                            onSignUpSuccess(email)
                                        } else {
                                            Toast.makeText(context, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StudyHubBlue),
                        shape = RoundedCornerShape(8.dp),
                        enabled = username.isNotBlank() && email.isNotBlank() && password.isNotBlank() && fullName.isNotBlank()
                    ) {
                        Text("Complete Sign Up", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun SignUpField(label: String, value: String, onValueChange: (String) -> Unit, isPassword: Boolean = false, keyboardType: KeyboardType = KeyboardType.Text) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(4.dp),
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
        )
    }
}

// -------------------- PROFILE SCREEN --------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(userEmail: String, onLogout: () -> Unit, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Profile", fontWeight = FontWeight.Bold) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } })
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(120.dp).clip(CircleShape).background(StudyHubBlue.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, modifier = Modifier.size(60.dp), tint = StudyHubBlue)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = userEmail.split("@")[0].uppercase(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(text = userEmail, style = MaterialTheme.typography.bodyLarge, color = Color.Gray)
            Spacer(modifier = Modifier.height(40.dp))
            Button(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = Color.Red), shape = RoundedCornerShape(12.dp)) {
                Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------- AUTH SCREENS --------------------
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
        Spacer(modifier = Modifier.height(40.dp))
        if (auth == null) Text("Demo Mode", color = Color.Red, style = MaterialTheme.typography.labelSmall)
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), shape = RoundedCornerShape(15.dp))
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
            }, modifier = Modifier.fillMaxWidth().height(50.dp), colors = ButtonDefaults.buttonColors(containerColor = StudyHubBlue), shape = RoundedCornerShape(15.dp)) { Text("Login") }
            TextButton(onClick = onNavigateToSignUp) { Text("Don't have an account? Sign Up", color = StudyHubBlue) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseDetailScreen(courseId: String, auth: FirebaseAuth?, onBack: () -> Unit, onEnrolled: () -> Unit) {
    val course = sampleCourses.find { it.id == courseId } ?: sampleCourses[0]
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Course Information") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            AsyncImage(
                model = course.imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(24.dp))

            Text(text = course.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = StudyHubBlue)
            Text(text = "Category: ${course.category} | Course ID: ${course.id}", style = MaterialTheme.typography.labelMedium, color = Color.Gray)

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Course Overview", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = course.overview, style = MaterialTheme.typography.bodyLarge, color = Color.DarkGray)

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Description", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = course.description, style = MaterialTheme.typography.bodyMedium, color = Color.DarkGray)

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val currentUser = auth?.currentUser
                    if (currentUser != null) {
                        val db = FirebaseFirestore.getInstance()
                        val enrollment = hashMapOf(
                            "userId" to currentUser.uid,
                            "userEmail" to currentUser.email,
                            "courseId" to course.id,
                            "courseTitle" to course.title,
                            "timestamp" to com.google.firebase.Timestamp.now()
                        )
                        db.collection("enrollments").add(enrollment)
                    }
                    onEnrolled()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StudyHubBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Enroll Now for ${course.newPrice}", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningOutcomesScreen(courseId: String, onBack: () -> Unit) {
    val course = sampleCourses.find { it.id == courseId } ?: sampleCourses[0]
    // DAGDAG: State para sa bawat module (1-8)
    var expandedModuleIndex by remember { mutableStateOf(-1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Learning Outcomes", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Course: ${course.title}",
                style = MaterialTheme.typography.titleLarge,
                color = StudyHubBlue,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(16.dp))

            // DAGDAG: Module Section 1-8
            Text(
                text = "Course Modules (1-8)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(text = "Tap a module to see information.", fontSize = 12.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))

            // Ginagawa ang 8 modules dynamically
            repeat(8) { index ->
                val moduleNumber = index + 1
                val isExpanded = expandedModuleIndex == index

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { expandedModuleIndex = if (isExpanded) -1 else index }
                        .animateContentSize(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = if(isExpanded) StudyHubBlue.copy(alpha = 0.1f) else Color.White),
                    border = androidx.compose.foundation.BorderStroke(1.dp, if(isExpanded) StudyHubBlue else Color.LightGray)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = StudyHubBlue
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Module $moduleNumber: ${getModuleTitle(moduleNumber, course.title)}",
                                fontWeight = FontWeight.Bold,
                                color = if (isExpanded) StudyHubBlue else Color.Black
                            )
                        }

                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = getModuleInfo(moduleNumber, course.title),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Expected Learning Outcomes:",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (course.learningOutcomes.isEmpty()) {
                Text("No outcomes defined yet for this course.")
            } else {
                course.learningOutcomes.forEach { outcome ->
                    Row(modifier = Modifier.padding(vertical = 4.dp)) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = StudyHubOrange, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = outcome, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = StudyHubBlue)
            ) {
                Text("Go Back to Dashboard")
            }
        }
    }
}

// DAGDAG: Helper functions para sa dynamic content ng modules
fun getModuleTitle(num: Int, title: String): String {
    return when(num) {
        1 -> "Introduction to the Field"
        2 -> "Core Fundamentals"
        3 -> "Practical Applications"
        4 -> "Advanced Techniques"
        5 -> "Industry Standards"
        6 -> "Case Studies & Analysis"
        7 -> "Professional Ethics"
        else -> "Final Mastery & Assessment"
    }
}

fun getModuleInfo(num: Int, title: String): String {
    return "Detailed information for Module $num of $title. This section covers key concepts, step-by-step guides, and interactive learning materials designed to help you master the subject efficiently."
}
