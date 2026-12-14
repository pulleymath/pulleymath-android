package com.freewheelin.pulley.legacy.model

import com.google.gson.Gson
import com.freewheelin.pulley.revision2023.model.StudyCategoryEnum
import org.junit.Test
import org.junit.Assert.assertEquals

class ProblemTest {
    @Test
    fun `json Object 변환이 잘 되어야 한다`() {
        val gson = Gson()
        val problem = gson.fromJson<Problem>("""

{
"studyID": 13769,
        "unitCode": 332100024,
        "answerData": "2",
        "userAnswer": "2",
        "problemID": 448247,
        "problemLevel": 1,
        "problemType": "객관식",
        "problemURL": "/math_problems/Mo/MO_201904/h3/201904_Ky_B/1_",
        "unit": "지수함수의 극한(1) : lim{x->0} e^x-1 /x 꼴의 극한",
        "parentProblemID": 0,
        "page": 0,
        "problemNum": 1,
        "category": "ORIGIN",
        "totalTimes": 50,
        "correctTimes": 18,
        "result": 1,
        "clear": false,
        "scrap": true
}

        """.trimIndent(), Problem::class.java)

        assertEquals(448247, problem.id)
        assertEquals(332100024, problem.unitCode)
        assertEquals(ProblemType.single, problem.problemType)
        assertEquals(1, problem.problemNum)
        assertEquals(0.36f, problem.correctRate)
        assertEquals(StudyCategoryEnum.ORIGIN, problem.rawCategory)
        assertEquals(false, problem.isClear)
        assertEquals(true, problem.isScrap)
    }

    private fun problemOf(rawType: String, prefix: String? = null, suffix: String? = null): Problem =
        Gson().fromJson<Problem>("""{"problemType": "$rawType"}""", Problem::class.java).apply {
            unitPrefix = prefix
            unitSuffix = suffix
        }

    @Test
    fun `객관식 답 1~5는 동그라미 숫자로 보여야 한다`() {
        val problem = problemOf("객관식")
        assertEquals("①", problem.displayAnswer("1"))
        assertEquals("②", problem.displayAnswer("2"))
        assertEquals("③", problem.displayAnswer("3"))
        assertEquals("④", problem.displayAnswer("4"))
        assertEquals("⑤", problem.displayAnswer("5"))
    }

    @Test
    fun `객관식 모름 답은 글자 그대로 보여야 한다`() {
        assertEquals("모름", problemOf("객관식").displayAnswer("모름"))
    }

    @Test
    fun `객관식 1~5 밖의 답은 ⑤로 바꾸지 않아야 한다`() {
        assertEquals("2,4", problemOf("객관식").displayAnswer("2,4"))
    }

    @Test
    fun `웹에서 모름으로 채점된 객관식은 오답이고 모름 그대로 보여야 한다`() {
        val problem = Gson().fromJson<Problem>(
            """{"problemType": "객관식", "answerData": "3", "userAnswer": "모름", "result": -2}""",
            Problem::class.java
        )
        assertEquals(Result.incorrect, problem.getResultByScoring())
        assertEquals(true, problem.isScoring())
        assertEquals("모름", problem.displayAnswer(problem.userAnswer!!))
    }

    @Test
    fun `주관식 모름 답은 단위 없이 글자 그대로 보여야 한다`() {
        val problem = problemOf("주관식", prefix = "약", suffix = "cm")
        assertEquals("모름", problem.displayAnswer("모름"))
        assertEquals("약 12cm", problem.displayAnswer("12"))
    }

    @Test
    fun `선다형 모름 답은 글자 그대로 보여야 한다`() {
        assertEquals("모름", problemOf("선다형").displayAnswer("모름"))
        assertEquals("1,3", problemOf("선다형").displayAnswer("1,3"))
    }
}
