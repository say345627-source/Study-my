package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [UserEntity::class, SubjectEntity::class, VideoEntity::class, ProgressEntity::class, BadgeEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "syrian_curriculum_database"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.appDao())
                    }
                }
            }
        }

        suspend fun populateInitialData(dao: AppDao) {
            // Seed Subjects for 9th Grade (التاسع)
            val sub9th1 = SubjectEntity("math_9", "الرياضيات", "9th", "calculate", "#5B5FEF", "أبرز المسائل والدروس لطلاب الصف التاسع الأساسي")
            val sub9th2 = SubjectEntity("physics_9", "الفيزياء والكيمياء", "9th", "bolt", "#14B8A6", "شرح مادة العلوم الفيزيائية والكيميائية وتجارب مبسطة")
            val sub9th3 = SubjectEntity("arabic_9", "اللغة العربية", "9th", "menu_book", "#22C55E", "قواعد النحو، البلاغة، النصوص الأدبية والإملاء")
            val sub9th4 = SubjectEntity("english_9", "اللغة الإنجليزية", "9th", "language", "#F59E0B", "قواعد اللغة الإنجليزية، النصوص ومراجعة شاملة للأسئلة الامتحانية")
            val sub9th5 = SubjectEntity("french_9", "اللغة الفرنسية", "9th", "translate", "#EC4899", "منهاج اللغة الفرنسية للصف التاسع مع القواعد والترجمة")
            val sub9th6 = SubjectEntity("social_9", "الاجتماعيات (تاريخ وجغرافيا)", "9th", "public", "#8B5CF6", "التاريخ والوطنية والجغرافيا للصف التاسع الأساسي")

            // Seed Subjects for Baccalaureate (البكالوريا السورية - علمي وأدبي)
            val subBac1 = SubjectEntity("math_bac", "الرياضيات", "baccalaureate", "calculate", "#5B5FEF", "التفاضل والتكامل، الاحتمالات، العقدية، الأشعة والجداءات")
            val subBac2 = SubjectEntity("physics_bac", "الفيزياء", "baccalaureate", "bolt", "#14B8A6", "الكهرباء، الأمواج، الميكانيك والنووية بشرح مفصل")
            val subBac3 = SubjectEntity("chemistry_bac", "الكيمياء", "baccalaureate", "science", "#10B981", "سرعة التفاعل، التوازن الكيميائي، الحموض والأملاح")
            val subBac4 = SubjectEntity("biology_bac", "العلوم الطبيعية", "baccalaureate", "eco", "#F97316", "التكاثر، الوراثة، العصبية والتنسيق الهرموني")
            val subBac5 = SubjectEntity("arabic_bac", "اللغة العربية", "baccalaureate", "menu_book", "#3B82F6", "النصوص الأدبية، القواعد، العروض، التعبير والإملاء")
            val subBac6 = SubjectEntity("english_bac", "اللغة الإنجليزية", "baccalaureate", "language", "#EF4444", "القطع الاستيعابية، القواعد، الكتابة والقواعد الامتحانية")
            val subBac7 = SubjectEntity("french_bac", "اللغة الفرنسية", "baccalaureate", "translate", "#EC4899", "منهاج البكالوريا للغة الفرنسية مع القواعد والموضوعات")
            val subBac8 = SubjectEntity("philosophy_bac", "الفلسفة وعلم الاجتماع", "baccalaureate", "psychology", "#8B5CF6", "منهاج الفلسفة والمنطق وعلم النفس والاجتماع")
            val subBac9 = SubjectEntity("history_bac", "التاريخ", "baccalaureate", "history", "#F59E0B", "التاريخ الحديث والمعاصر للبكالوريا")
            val subBac10 = SubjectEntity("religion_bac", "التربية الإسلامية / الديانة", "baccalaureate", "menu_book", "#22C55E", "القرآن الكريم، الفقه، السيرة والأحكام")

            dao.insertSubjects(listOf(
                sub9th1, sub9th2, sub9th3, sub9th4, sub9th5, sub9th6,
                subBac1, subBac2, subBac3, subBac4, subBac5, subBac6, subBac7, subBac8, subBac9, subBac10
            ))

            // Seed Videos for 9th Grade Mathematics
            val v1 = VideoEntity("v9_1", "مقدمة في الأعداد الحقيقية والجذور", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ", "math_9", "9th", "", 1)
            val v2 = VideoEntity("v9_2", "حل المعادلات من الدرجة الأولى بمجهول واحد", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ", "math_9", "9th", "", 2)
            val v3 = VideoEntity("v9_3", "الأشعة في المستوي والإحداثيات", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ", "math_9", "9th", "", 3)
            val v4 = VideoEntity("v9_4", "الاشعة والانسحاب في الهندسة الفراغية", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ", "math_9", "9th", "", 4)

            // Seed Videos for 9th Grade Physics
            val v9_p1 = VideoEntity("v9_p1", "القوى والتحريك في الفيزياء", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ", "physics_9", "9th", "", 1)
            val v9_p2 = VideoEntity("v9_p2", "الضغط والسوائل الساكنة", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ", "physics_9", "9th", "", 2)

            // Seed Videos for Baccalaureate Math
            val vb_1 = VideoEntity("vb_1", "الأعداد العقدية الشكل الجبري والتربوي", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ", "math_bac", "baccalaureate", "", 1)
            val vb_2 = VideoEntity("vb_2", "التحويلات الهندسية في الأعداد العقدية", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ", "math_bac", "baccalaureate", "", 2)
            val vb_3 = VideoEntity("vb_3", "حساب المثلثات والجداء السلمي", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ", "math_bac", "baccalaureate", "", 3)

            // Seed Videos for Baccalaureate Physics
            val vbp_1 = VideoEntity("vbp_1", "الأمواج المستعرضة والطولية في النواس", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ", "physics_bac", "baccalaureate", "", 1)
            val vbp_2 = VideoEntity("vbp_2", "الكهرباء التيار المتناوب الجيبي", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "dQw4w9WgXcQ", "physics_bac", "baccalaureate", "", 2)

            dao.insertVideo(v1)
            dao.insertVideo(v2)
            dao.insertVideo(v3)
            dao.insertVideo(v4)
            dao.insertVideo(v9_p1)
            dao.insertVideo(v9_p2)
            dao.insertVideo(vb_1)
            dao.insertVideo(vb_2)
            dao.insertVideo(vb_3)
            dao.insertVideo(vbp_1)
            dao.insertVideo(vbp_2)

            // Seed Badges
            val badges = listOf(
                BadgeEntity("b1", "البداية الموفقة", "أنهيت أول درس بنجاح", "first_lesson", 1, "emoji_events"),
                BadgeEntity("b2", "طالب مجتهد", "أتممت 5 دروس تعليمية", "lessons_count", 5, "school"),
                BadgeEntity("b3", "نجم الأسبوع", "واصلت الدراسة 3 أيام متتالية", "streak", 3, "local_fire_department"),
                BadgeEntity("b4", "خبير المنهاج", "أتممت 10 دروس تعليمية", "lessons_count", 10, "military_tech")
            )
            dao.insertBadges(badges)
        }
    }
}
