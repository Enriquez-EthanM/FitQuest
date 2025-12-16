package com.example.fitquest.module6and7.functions

import com.example.fitquest.module6and7.dataclass.QuizQuestion

object QuizRepository {
    
    private val allQuestions = listOf(
        // Chest Questions
        QuizQuestion(
            id = "chest_1",
            question = "Which muscle does the bench press primarily target?",
            options = listOf("Pectoralis Major", "Latissimus Dorsi", "Trapezius", "Deltoid"),
            correctAnswer = "Pectoralis Major",
            explanation = "The bench press is one of the best exercises for developing the pectoralis major (chest muscle).",
            muscleGroup = "Chest",
            difficulty = "Easy"
        ),
        QuizQuestion(
            id = "chest_2",
            question = "What is the ideal grip width for maximum chest activation in bench press?",
            options = listOf("Shoulder width", "Wider than shoulder width", "Narrower than shoulder width", "Depends on the person"),
            correctAnswer = "Wider than shoulder width",
            explanation = "A wider grip (1.5x shoulder width) maximizes chest activation during bench press.",
            muscleGroup = "Chest",
            difficulty = "Medium"
        ),
        QuizQuestion(
            id = "chest_3",
            question = "Which of these is NOT a chest exercise?",
            options = listOf("Incline Dumbbell Press", "Lat Pulldown", "Decline Bench Press", "Chest Fly"),
            correctAnswer = "Lat Pulldown",
            explanation = "Lat pulldown is a back exercise that targets the latissimus dorsi muscle.",
            muscleGroup = "Chest",
            difficulty = "Easy"
        ),

        // Back Questions
        QuizQuestion(
            id = "back_1",
            question = "Which exercise is best for developing a wider back?",
            options = listOf("Barbell Rows", "Lat Pulldowns", "Reverse Pec Deck", "Shrugs"),
            correctAnswer = "Lat Pulldowns",
            explanation = "Lat pulldowns specifically target the lat muscles and are excellent for width development.",
            muscleGroup = "Back",
            difficulty = "Easy"
        ),
        QuizQuestion(
            id = "back_2",
            question = "What is the primary benefit of deadlifts for back development?",
            options = listOf("Only back width", "Overall back thickness and strength", "Only lower back", "No back benefit"),
            correctAnswer = "Overall back thickness and strength",
            explanation = "Deadlifts build both thickness (through the middle back) and overall back strength.",
            muscleGroup = "Back",
            difficulty = "Medium"
        ),
        QuizQuestion(
            id = "back_3",
            question = "Which muscle is the primary target of barbell rows?",
            options = listOf("Trapezius", "Latissimus Dorsi", "Rhomboid", "All of the above"),
            correctAnswer = "All of the above",
            explanation = "Barbell rows engage multiple back muscles including lats, traps, and rhomboids.",
            muscleGroup = "Back",
            difficulty = "Hard"
        ),

        // Shoulders Questions
        QuizQuestion(
            id = "shoulders_1",
            question = "How many heads does the deltoid muscle have?",
            options = listOf("Two", "Three", "Four", "Five"),
            correctAnswer = "Three",
            explanation = "The deltoid has three heads: anterior (front), lateral (middle), and posterior (rear).",
            muscleGroup = "Shoulders",
            difficulty = "Easy"
        ),
        QuizQuestion(
            id = "shoulders_2",
            question = "Which exercise best targets the lateral deltoids?",
            options = listOf("Barbell Bench Press", "Lateral Raises", "Shrugs", "Bicep Curls"),
            correctAnswer = "Lateral Raises",
            explanation = "Lateral raises isolate the lateral deltoids, which are responsible for shoulder width.",
            muscleGroup = "Shoulders",
            difficulty = "Easy"
        ),
        QuizQuestion(
            id = "shoulders_3",
            question = "What angle should your elbows be at during an overhead press for maximum shoulder activation?",
            options = listOf("90 degrees", "120 degrees", "45 degrees", "180 degrees"),
            correctAnswer = "90 degrees",
            explanation = "Keeping elbows at approximately 90 degrees ensures proper form and maximum shoulder engagement.",
            muscleGroup = "Shoulders",
            difficulty = "Medium"
        ),

        // Biceps Questions
        QuizQuestion(
            id = "biceps_1",
            question = "What is the primary function of the biceps?",
            options = listOf("Arm extension", "Arm flexion", "Shoulder abduction", "Wrist rotation"),
            correctAnswer = "Arm flexion",
            explanation = "The biceps primary function is elbow flexion (bending the arm).",
            muscleGroup = "Biceps",
            difficulty = "Easy"
        ),
        QuizQuestion(
            id = "biceps_2",
            question = "Which grip width is best for overall bicep development?",
            options = listOf("Narrow grip", "Shoulder width grip", "Wide grip", "Alternating grips"),
            correctAnswer = "Shoulder width grip",
            explanation = "Shoulder width grip allows for balanced development of all bicep fibers.",
            muscleGroup = "Biceps",
            difficulty = "Medium"
        ),
        QuizQuestion(
            id = "biceps_3",
            question = "What is the function of the brachialis muscle?",
            options = listOf("Wrist extension", "Shoulder rotation", "Elbow flexion", "Thumb opposition"),
            correctAnswer = "Elbow flexion",
            explanation = "The brachialis, located under the biceps, also assists in elbow flexion and pulling movements.",
            muscleGroup = "Biceps",
            difficulty = "Hard"
        ),

        // Triceps Questions
        QuizQuestion(
            id = "triceps_1",
            question = "How many heads does the triceps have?",
            options = listOf("Two", "Three", "Four", "Five"),
            correctAnswer = "Three",
            explanation = "The triceps has three heads: long head, medial head, and lateral head.",
            muscleGroup = "Triceps",
            difficulty = "Easy"
        ),
        QuizQuestion(
            id = "triceps_2",
            question = "Which exercise primarily targets the long head of the triceps?",
            options = listOf("Pushdowns", "Overhead Extensions", "Dips", "Close-grip Bench Press"),
            correctAnswer = "Overhead Extensions",
            explanation = "Overhead extensions stretch and target the long head of the triceps.",
            muscleGroup = "Triceps",
            difficulty = "Medium"
        ),
        QuizQuestion(
            id = "triceps_3",
            question = "What is the primary function of the triceps?",
            options = listOf("Arm flexion", "Arm extension", "Shoulder rotation", "Wrist extension"),
            correctAnswer = "Arm extension",
            explanation = "The triceps primary function is elbow extension (straightening the arm).",
            muscleGroup = "Triceps",
            difficulty = "Easy"
        ),

        // Legs Questions
        QuizQuestion(
            id = "legs_1",
            question = "Which muscle is the largest in the human body?",
            options = listOf("Glute Maximus", "Quadriceps", "Hamstring", "Gastrocnemius"),
            correctAnswer = "Glute Maximus",
            explanation = "The glute maximus is the largest muscle in the human body.",
            muscleGroup = "Glutes",
            difficulty = "Easy"
        ),
        QuizQuestion(
            id = "legs_2",
            question = "What do squats primarily target?",
            options = listOf("Quadriceps only", "Hamstrings only", "Quads, Hamstrings, and Glutes", "Calves only"),
            correctAnswer = "Quads, Hamstrings, and Glutes",
            explanation = "Squats are a compound exercise that targets multiple leg muscles.",
            muscleGroup = "Quads",
            difficulty = "Easy"
        ),
        QuizQuestion(
            id = "legs_3",
            question = "Which of these is an isolation exercise for the hamstrings?",
            options = listOf("Barbell Squat", "Leg Curl", "Leg Press", "Deadlift"),
            correctAnswer = "Leg Curl",
            explanation = "Leg curls isolate the hamstring muscles without involving other major muscle groups.",
            muscleGroup = "Hamstrings",
            difficulty = "Medium"
        ),

        // Core Questions
        QuizQuestion(
            id = "core_1",
            question = "What is the primary function of the rectus abdominis?",
            options = listOf("Spinal rotation", "Spinal flexion", "Spinal extension", "Lateral flexion"),
            correctAnswer = "Spinal flexion",
            explanation = "The rectus abdominis is responsible for spinal flexion (crunching motion).",
            muscleGroup = "Core",
            difficulty = "Easy"
        ),
        QuizQuestion(
            id = "core_2",
            question = "Which exercise best targets the obliques?",
            options = listOf("Crunches", "Planks", "Russian Twists", "Leg Raises"),
            correctAnswer = "Russian Twists",
            explanation = "Russian twists involve rotational movement that effectively targets the oblique muscles.",
            muscleGroup = "Core",
            difficulty = "Medium"
        ),
        QuizQuestion(
            id = "core_3",
            question = "What is the transverse abdominis responsible for?",
            options = listOf("Spinal flexion", "Spinal rotation", "Stabilizing the spine", "Hip flexion"),
            correctAnswer = "Stabilizing the spine",
            explanation = "The transverse abdominis is the deepest core muscle and provides spinal stabilization.",
            muscleGroup = "Core",
            difficulty = "Hard"
        )
    )

    fun getQuestionsByMuscleGroup(muscleGroup: String, count: Int = 3): List<QuizQuestion> {
        return allQuestions
            .filter { it.muscleGroup == muscleGroup }
            .shuffled()
            .take(count)
    }

    fun getRandomQuestions(count: Int = 3): List<QuizQuestion> {
        return allQuestions.shuffled().take(count)
    }

    fun getQuestionById(id: String): QuizQuestion? {
        return allQuestions.find { it.id == id }
    }
}
