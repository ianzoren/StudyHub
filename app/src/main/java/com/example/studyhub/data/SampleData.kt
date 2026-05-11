package com.example.studyhub.data

import com.example.studyhub.data.model.Course
import com.example.studyhub.data.model.Module

fun generateDefaultModules(courseTitle: String): List<Module> {
    return (1..8).map { i ->
        Module("Module $i: Core Essentials", "This comprehensive module provides specialized training for $courseTitle focusing on level $i requirements. It includes interactive lessons, practical exercises, and assessments to ensure professional mastery.")
    }
}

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

val sampleCourses = listOf(
    // HEALTH AND FITNESS
    Course("1", "Beauty Therapy Diploma: Skincare & Massage Level 7",
        "https://images.unsplash.com/photo-1570172619644-dfd03ed5d881?q=80&w=400",
        "CPD certified course for beauty professionals.", "£429", "£20", 4.8f, 0, "HEALTH AND FITNESS",
        "This level 7 diploma offers an in-depth exploration of advanced skincare and massage techniques. You will learn about skin anatomy, facial treatments, and the art of professional massage to provide high-quality therapy services.",
        listOf("Understand skin anatomy and types", "Master advanced massage techniques", "Learn about essential oils and aromatherapy", "Develop professional salon ethics"),
        generateDefaultModules("Beauty Therapy")),

    Course("2", "Massage Therapy: Aromatherapy & Reflexology",
        "https://images.unsplash.com/photo-1544161515-4ae6ce6db874?q=80&w=400",
        "Deep dive into therapeutic massage.", "£429", "£20", 4.9f, 0, "HEALTH AND FITNESS",
        "Gain specialized knowledge in aromatherapy and reflexology. This course covers how to use essential oils for healing and how to apply pressure to reflex points on the feet and hands to improve overall health.",
        listOf("Learn lymphatic drainage methods", "Identify reflexology points", "Practice safe aromatherapy application", "Enhance client relaxation techniques"),
        generateDefaultModules("Massage Therapy")),

    Course("10", "Fitness Instructor & Personal Training",
        "https://images.unsplash.com/photo-1517836357463-d25dfeac3438?q=80&w=400",
        "Become a certified fitness coach.", "£429", "£20", 4.5f, 0, "HEALTH AND FITNESS",
        "Start your career in the fitness industry. This course provides the foundational knowledge required to design effective exercise programs and provide nutritional guidance to clients of all levels.",
        listOf("Master exercise physiology", "Create customized nutrition plans", "Conduct fitness assessments", "Learn safe gym instruction"),
        generateDefaultModules("Fitness Instructor")),

    // IT & SOFTWARE
    Course("6", "SQL For Data Analytics & Database Development",
        "https://images.unsplash.com/photo-1544383835-bda2bc66a55d?q=80&w=400",
        "Master SQL for modern data analytics.", "£429", "£20", 4.8f, 0, "IT & SOFTWARE",
        "Data is the new oil. Learn how to extract, manipulate, and analyze data using SQL. This course covers everything from basic queries to complex database design and optimization.",
        listOf("Write complex SQL queries", "Understand database design principles", "Perform data analysis with real-world sets", "Master Joins and Subqueries"),
        generateDefaultModules("SQL Data")),

    Course("9", "Cyber Security Training Level 3",
        "https://images.unsplash.com/photo-1550751827-4bd374c3f58b?q=80&w=400",
        "Secure systems from online threats.", "£429", "£20", 4.7f, 0, "IT & SOFTWARE",
        "Protect digital assets and infrastructures. This course introduces the core concepts of cybersecurity, including network defense, ethical hacking, and risk management strategies.",
        listOf("Identify network security vulnerabilities", "Understand cryptography basics", "Learn ethical hacking concepts", "Develop security protocols"),
        generateDefaultModules("Cyber Security")),

    Course("11", "Python Programming for Beginners",
        "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?q=80&w=400",
        "Start your coding journey with Python.", "£429", "£20", 4.9f, 0, "IT & SOFTWARE",
        "Python is the most versatile language today. This beginner-friendly course teaches you the syntax, logic, and libraries needed to build automation scripts and basic applications.",
        listOf("Master Python syntax", "Work with data structures", "Learn Object-oriented programming", "Use Python for automation"),
        generateDefaultModules("Python Programming")),

    // MANAGEMENT
    Course("7", "Project Management Basic to Advanced",
        "https://images.unsplash.com/photo-1531403009284-440f080d1e12?q=80&w=400",
        "Complete project management roadmap.", "£429", "£20", 4.6f, 0, "MANAGEMENT",
        "Become an effective project leader. Learn the methodologies used by professionals worldwide to deliver projects on time and within budget, from initiation to closure.",
        listOf("Define clear project scopes", "Create realistic schedules", "Perform risk management", "Lead diverse project teams"),
        generateDefaultModules("Project Management")),

    Course("12", "Operations Management Level 5",
        "https://images.unsplash.com/photo-1454165833767-027ff33027b4?q=80&w=400",
        "Master supply chain and operations.", "£429", "£20", 4.4f, 0, "MANAGEMENT",
        "Optimize business processes for maximum efficiency. This level 5 course covers supply chain management, quality control, and strategic planning for large-scale operations.",
        listOf("Implement process improvements", "Master quality control techniques", "Optimize resource allocation", "Understand supply chain logistics"),
        generateDefaultModules("Operations")),

    Course("13", "Leadership & Team Management",
        "https://images.unsplash.com/photo-1519389950473-47ba0277781c?q=80&w=400",
        "Lead teams effectively.", "£429", "£20", 4.8f, 0, "MANAGEMENT",
        "Great leaders are made, not born. Develop your emotional intelligence, communication skills, and conflict resolution abilities to manage and inspire high-performing teams.",
        listOf("Master conflict resolution", "Apply motivation techniques", "Develop strategic vision", "Improve team communication"),
        generateDefaultModules("Leadership")),

    // TEACHING AND EDUCATION
    Course("8", "Advanced Teaching Assistant Diploma",
        "https://images.unsplash.com/photo-1524178232363-1fb2b075b655?q=80&w=400",
        "Empower students through better teaching.", "£429", "£20", 4.9f, 0, "TEACHING AND EDUCATION",
        "Support students effectively in the classroom. This diploma covers advanced strategies for assisting teachers, supporting individual learning needs, and managing classroom behavior.",
        listOf("Understand various learning styles", "Support classroom management", "Identify special education needs (SEN)", "Develop student engagement activities"),
        generateDefaultModules("Teaching Assistant")),

    Course("14", "Early Years Foundation Stage (EYFS)",
        "https://images.unsplash.com/photo-1503676260728-1c00da094a0b?q=80&w=400",
        "Early childhood education training.", "£429", "£20", 4.7f, 0, "TEACHING AND EDUCATION",
        "Learn the statutory framework for early years development. This course focuses on child development stages, learning through play, and ensuring a safe environment for young children.",
        listOf("Master child development stages", "Ensure safe learning environments", "Encourage learning through play", "Understand EYFS requirements"),
        generateDefaultModules("EYFS")),

    Course("15", "SEN Teaching Assistant",
        "https://images.unsplash.com/photo-1544717297-fa154daaf762?q=80&w=400",
        "Special Educational Needs support.", "£429", "£20", 4.6f, 0, "TEACHING AND EDUCATION",
        "Specialize in supporting students with disabilities or learning difficulties. Learn how to adapt lessons, provide emotional support, and create inclusive educational environments.",
        listOf("Implement inclusion strategies", "Support communication needs", "Manage behavioral challenges", "Adapt curriculum for SEN"),
        generateDefaultModules("SEN Teaching")),

    // BUSINESS
    Course("5", "Interpreter Diploma Level 3",
        "https://images.unsplash.com/photo-1521791136064-7986c2923216?q=80&w=400",
        "Learn professional interpreting skills.", "£429", "£20", 5f, 0, "BUSINESS",
        "Bridge the communication gap between languages. This level 3 diploma teaches professional interpreting techniques, code of ethics, and sector-specific terminology for business and legal environments.",
        listOf("Master consecutive interpreting", "Follow professional ethics", "Use technical business terminology", "Improve listening and memory skills"),
        generateDefaultModules("Interpreter")),

    Course("16", "Digital Marketing Strategy",
        "https://images.unsplash.com/photo-1460925895917-afdab827c52f?q=80&w=400",
        "Grow businesses online.", "£429", "£20", 4.8f, 0, "BUSINESS",
        "Dominate the online marketplace. Learn how to create comprehensive digital marketing strategies using SEO, social media, email marketing, and paid advertising to drive business growth.",
        listOf("Optimize for SEO", "Create effective content strategies", "Manage social media ads", "Analyze marketing data"),
        generateDefaultModules("Digital Marketing")),

    Course("17", "Business Analyst Certification",
        "https://images.unsplash.com/photo-1507679799987-c73779587ccf?q=80&w=400",
        "Analyze business data for growth.", "£429", "£20", 4.5f, 0, "BUSINESS",
        "Become the link between IT and business. Learn how to analyze data to identify business needs, propose solutions, and improve processes through data-driven insights.",
        listOf("Apply data visualization tools", "Gather project requirements", "Analyze business processes", "Facilitate stakeholder meetings"),
        generateDefaultModules("Business Analyst")),

    // HEALTH & SAFETY
    Course("18", "Workplace Health and Safety Level 2",
        "https://images.unsplash.com/photo-1581092918056-0c4c3acd3789?q=80&w=400",
        "Safety standards for workplaces.", "£429", "£20", 4.7f, 0, "HEALTH & SAFETY",
        "Ensure a safe working environment. This course covers the legal responsibilities of employers and employees, hazard identification, and risk assessment protocols.",
        listOf("Identify workplace hazards", "Perform risk assessments", "Understand safety regulations", "Implement emergency plans"),
        generateDefaultModules("Workplace Safety")),

    Course("19", "Fire Safety & Fire Marshal Training",
        "https://images.unsplash.com/photo-1599700403969-f77b3aa74837?q=80&w=400",
        "Prevent and manage fire risks.", "£429", "£20", 4.9f, 0, "HEALTH & SAFETY",
        "Become a designated fire marshal. Learn how to prevent fires, manage evacuation procedures, and use fire safety equipment correctly to protect lives and property.",
        listOf("Identify fire risks", "Lead evacuation procedures", "Operate fire extinguishers", "Create fire safety reports"),
        generateDefaultModules("Fire Safety")),

    Course("20", "First Aid at Work",
        "https://images.unsplash.com/photo-1516549655169-df83a0774514?q=80&w=400",
        "Essential first aid skills.", "£429", "£20", 4.8f, 0, "HEALTH & SAFETY",
        "Be prepared for any medical emergency. This comprehensive course teaches life-saving skills including CPR, wound care, and managing unconscious patients until professional help arrives.",
        listOf("Perform basic CPR", "Manage minor and major wounds", "Identify signs of shock", "Handle work-related injuries"),
        generateDefaultModules("First Aid")),

    // ENGINEERING & TECHNOLOGY
    Course("4", "Level 3 Heating, Ventilation & Air Conditioning (HVAC)",
        "https://images.unsplash.com/photo-1581094288338-2314dddb7ecb?q=80&w=400",
        "Professional HVAC training.", "£429", "£20", 4.5f, 0, "ENGINEERING & TECHNOLOGY",
        "Master the systems that control indoor environments. Learn about the installation, maintenance, and repair of heating, cooling, and ventilation systems for residential and commercial use.",
        listOf("Understand refrigeration cycles", "Learn HVAC system maintenance", "Master safety protocols", "Identify system malfunctions"),
        generateDefaultModules("HVAC")),

    Course("21", "Electrical Engineering Level 3",
        "https://images.unsplash.com/photo-1517077304055-6e89abf09801?q=80&w=400",
        "Fundamentals of electrical systems.", "£429", "£20", 4.6f, 0, "ENGINEERING & TECHNOLOGY",
        "Explore the principles of electricity. This course covers circuit analysis, power generation, and distribution systems, preparing you for a career in electrical engineering.",
        listOf("Analyze electrical circuits", "Understand power distribution", "Follow electrical safety standards", "Work with electrical diagrams"),
        generateDefaultModules("Electrical")),

    Course("22", "Civil Engineering Principles",
        "https://images.unsplash.com/photo-1503387762-592dea58ef23?q=80&w=400",
        "Infrastructure and design basics.", "£429", "£20", 4.4f, 0, "ENGINEERING & TECHNOLOGY",
        "Design the world around you. This course introduces the fundamental principles of structural mechanics, building materials, and surveying used in infrastructure projects.",
        listOf("Master structural mechanics", "Identify building materials", "Learn surveying basics", "Understand civil design logic"),
        generateDefaultModules("Civil Engineering")),

    // HEALTH AND SOCIAL CARE
    Course("3", "Counselling & Therapy Skills",
        "https://images.unsplash.com/photo-1573497019940-1c28c88b4f3e?q=80&w=400",
        "Professional counselling techniques.", "£429", "£20", 4.7f, 0, "HEALTH AND SOCIAL CARE",
        "Develop the skills to support people through difficult times. This course teaches the psychological foundations of therapy and practical communication techniques for effective counselling.",
        listOf("Develop active listening skills", "Understand psychological theories", "Build therapeutic relationships", "Manage client confidentiality"),
        generateDefaultModules("Counselling")),

    Course("23", "Social Care Level 3 Certificate",
        "https://images.unsplash.com/photo-1576765608535-5f04d1e3f289?q=80&w=400",
        "Caring for the community.", "£429", "£20", 4.8f, 0, "HEALTH AND SOCIAL CARE",
        "Make a difference in the lives of vulnerable adults and children. Learn how to provide person-centered care, ensure safeguarding, and communicate effectively in a care setting.",
        listOf("Master communication in care", "Identify safeguarding needs", "Provide person-centered support", "Understand social care laws"),
        generateDefaultModules("Social Care")),

    Course("24", "Mental Health Awareness",
        "https://images.unsplash.com/photo-1527137342181-19aab11a8ee8?q=80&w=400",
        "Support mental well-being.", "£429", "£20", 4.9f, 0, "HEALTH AND SOCIAL CARE",
        "Promote mental health understanding. This course covers various mental health disorders, how to recognize symptoms, and strategies for supporting individuals in crisis.",
        listOf("Understand mental disorders", "Reduce mental health stigma", "Apply support strategies", "Improve emotional well-being"),
        generateDefaultModules("Mental Health")),

    // QUALITY LICENCE SCHEME
    Course("25", "QLS Level 5 Diploma in Human Resources",
        "https://images.unsplash.com/photo-1521791136064-7986c2923216?q=80&w=400",
        "HR management according to QLS.", "£429", "£20", 4.7f, 0, "QUALITY LICENCE SCHEME",
        "Manage people strategically. This QLS endorsed diploma covers employee relations, recruitment planning, and performance management to help you excel in HR leadership.",
        listOf("Manage employee relations", "Plan effective recruitment", "Implement performance management", "Understand HR legal frameworks"),
        generateDefaultModules("Human Resources")),

    Course("26", "QLS Level 4 Office Administration",
        "https://images.unsplash.com/photo-1497215728101-856f4ea42174?q=80&w=400",
        "Professional office management.", "£429", "£20", 4.6f, 0, "QUALITY LICENCE SCHEME",
        "Run an efficient office. Master the administrative skills required for high-level office management, including data management, communication, and meeting organization.",
        listOf("Communicate effectively in business", "Manage office data systems", "Organize professional meetings", "Improve administrative efficiency"),
        generateDefaultModules("Office Admin")),

    Course("27", "QLS Level 3 Customer Service",
        "https://images.unsplash.com/photo-1534536281715-e28d76689b4d?q=80&w=400",
        "Deliver excellence in care.", "£429", "£20", 4.8f, 0, "QUALITY LICENCE SCHEME",
        "Provide world-class customer service. Learn how to handle complaints, build client loyalty, and communicate effectively to enhance the reputation of any business.",
        listOf("Improve communication skills", "Handle difficult complaints", "Build long-term client loyalty", "Understand customer psychology"),
        generateDefaultModules("Customer Service"))
)
