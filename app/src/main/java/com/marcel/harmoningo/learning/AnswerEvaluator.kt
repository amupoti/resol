package com.marcel.harmoningo.learning

object AnswerEvaluator {
    fun evaluate(exercise: Exercise, answer: Answer): Feedback = when (exercise) {
        is ChoiceExercise -> {
            val option = (answer as Answer.Choice).option
            Feedback(option == exercise.correct, exercise.options[option].whyWrong)
        }
    }
}
