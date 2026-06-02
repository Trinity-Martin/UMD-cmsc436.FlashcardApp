package com.example.flashcardproj

class Flashcard(private var question : String, private var answer : String)
{

    private var learnStatus : Status = Status.UNDETERMINED


    public fun getQuestion() : String
    {
        return question
    }

    public fun getAnswer() : String
    {
        return answer
    }

    public fun changeQuestion(newQuestion : String) : Unit
    {
        this.question = newQuestion
    }

    public fun changeAnswer(newAnswer : String) : Unit
    {
        this.answer = newAnswer
    }

    public fun setStatus(newStatus : Status) : Unit
    {
        learnStatus = newStatus
    }

}

public enum class Status //user sets if they learned the card or not
{
    LEARNED, NOT_LEARNED, UNDETERMINED
}