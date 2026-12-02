package com.example.fittrackai.data

object SessionRepository {
    private val sessions = mutableListOf(
        SessionItem("Morning Walk", "Today, 08:30 AM", "3,420 steps", "2.6 km", "180 kcal", "24 min"),
        SessionItem("Evening Jog", "Yesterday, 06:15 PM", "5,120 steps", "4.1 km", "310 kcal", "35 min"),
        SessionItem("Park Stroll", "May 14, 04:00 PM", "2,890 steps", "2.1 km", "145 kcal", "20 min"),
        SessionItem("Interval Walk", "May 13, 07:00 AM", "6,400 steps", "5.0 km", "380 kcal", "42 min"),
        SessionItem("Weekend Hike", "May 12, 09:10 AM", "9,850 steps", "7.8 km", "620 kcal", "1h 25m")
    )

    fun addSession(session: SessionItem) {
        sessions.add(0, session)
    }

    fun getDailySessions(): List<SessionItem> {
        return sessions.filter { it.date.contains("Today", ignoreCase = true) }
    }

    fun getWeeklySessions(): List<SessionItem> {
        return sessions
    }

    fun getMonthlySessions(): List<SessionItem> {
        return sessions + listOf(
            SessionItem("Long Endurance Hike", "May 10, 08:00 AM", "14,200 steps", "11.2 km", "890 kcal", "2h 10m"),
            SessionItem("City Explorer", "May 05, 02:00 PM", "12,100 steps", "9.4 km", "740 kcal", "1h 50m")
        )
    }
}
