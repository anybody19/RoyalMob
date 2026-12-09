package com.royal.pokerclub.data.local

data class Event(val name: String, val kind: String, val date: String, val time: String, val seats: String, val status: String)

val sampleEvents = listOf(
    Event("ROYAL Evening", "Freezeout · 50 000 ₽", "Сегодня, 9 декабря", "19:30", "8 из 36", "Регистрация открыта"),
    Event("High Stakes Friday", "NLH · 100 000 ₽", "Пятница, 11 декабря", "20:00", "12 из 24", "Регистрация открыта"),
    Event("Sunday Main Event", "Deepstack · 75 000 ₽", "Воскресенье, 13 декабря", "18:00", "21 из 48", "Скоро")
)
