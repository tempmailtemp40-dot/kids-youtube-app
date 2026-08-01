package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [KeywordEntity::class, VideoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun keywordDao(): KeywordDao
    abstract fun videoDao(): VideoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "youtube_parent_kids_db"
                )
                    .addCallback(DatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.keywordDao(), database.videoDao())
                    }
                }
            }
        }

        private suspend fun populateInitialData(keywordDao: KeywordDao, videoDao: VideoDao) {
            // Default parent keywords as requested by user
            val initialKeywords = listOf(
                KeywordEntity(keyword = "tom and jerry", category = "Classic Cartoons", isEnabled = true),
                KeywordEntity(keyword = "bugs bunny show", category = "Looney Tunes", isEnabled = true),
                KeywordEntity(keyword = "paw patrol", category = "Rescue Adventures", isEnabled = true)
            )
            initialKeywords.forEach { keywordDao.insertKeyword(it) }

            // Pre-populated catalog of YouTube video clones matching parent keywords
            val initialVideos = listOf(
                // Tom and Jerry
                VideoEntity(
                    id = "tj_01",
                    title = "Tom and Jerry - Classic Chase Extra Fun! (Full Episode)",
                    channelName = "WB Kids Official",
                    description = "Jerry outsmarts Tom in hilarious classic chase maneuvers through the kitchen and backyard!",
                    duration = "10:24",
                    thumbnailUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=800&q=80",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                    keywordTag = "tom and jerry",
                    addedByParent = true,
                    viewsCount = "2.4M views",
                    uploadedTimeAgo = "3 days ago",
                    category = "Tom & Jerry"
                ),
                VideoEntity(
                    id = "tj_02",
                    title = "Tom & Jerry - Mouse Trap Mayhem & Cheese Festival",
                    channelName = "Tom & Jerry Central",
                    description = "Watch Tom construct the ultimate mouse trap while Jerry gets his favorite Swiss cheese!",
                    duration = "08:15",
                    thumbnailUrl = "https://images.unsplash.com/photo-1563089145-599997674d42?w=800&q=80",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                    keywordTag = "tom and jerry",
                    addedByParent = true,
                    viewsCount = "1.8M views",
                    uploadedTimeAgo = "1 week ago",
                    category = "Tom & Jerry"
                ),
                VideoEntity(
                    id = "tj_03",
                    title = "Tom & Jerry - Concert Pianist Fiasco",
                    channelName = "WB Classics",
                    description = "Tom plays a classical piano masterpiece while Jerry tries to take a nap inside the piano hammers!",
                    duration = "07:45",
                    thumbnailUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=800&q=80",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    keywordTag = "tom and jerry",
                    addedByParent = true,
                    viewsCount = "4.1M views",
                    uploadedTimeAgo = "2 weeks ago",
                    category = "Tom & Jerry"
                ),

                // Bugs Bunny Show
                VideoEntity(
                    id = "bb_01",
                    title = "Bugs Bunny Show - Duck Season vs Rabbit Season",
                    channelName = "Looney Tunes World",
                    description = "Bugs Bunny and Daffy Duck get into a hilarious debate with Elmer Fudd in the forest!",
                    duration = "09:30",
                    thumbnailUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?w=800&q=80",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4",
                    keywordTag = "bugs bunny show",
                    addedByParent = true,
                    viewsCount = "3.2M views",
                    uploadedTimeAgo = "4 days ago",
                    category = "Bugs Bunny"
                ),
                VideoEntity(
                    id = "bb_02",
                    title = "Bugs Bunny - Opera Night & Maestro Madness",
                    channelName = "Looney Tunes World",
                    description = "Bugs Bunny conducts a grand symphony orchestra and causes hilarious operatic mayhem!",
                    duration = "06:50",
                    thumbnailUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=800&q=80",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4",
                    keywordTag = "bugs bunny show",
                    addedByParent = true,
                    viewsCount = "950K views",
                    uploadedTimeAgo = "5 days ago",
                    category = "Bugs Bunny"
                ),

                // Paw Patrol
                VideoEntity(
                    id = "pp_01",
                    title = "Paw Patrol - Ultimate Puppy Rescue Mission!",
                    channelName = "Nick Jr. Kids",
                    description = "Chase, Marshall, and Skye save Adventure Bay from a stormy day breakdown!",
                    duration = "12:10",
                    thumbnailUrl = "https://images.unsplash.com/photo-1583511655857-d19b40a7a54e?w=800&q=80",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4",
                    keywordTag = "paw patrol",
                    addedByParent = true,
                    viewsCount = "5.6M views",
                    uploadedTimeAgo = "2 days ago",
                    category = "Paw Patrol"
                ),

                // Additional popular videos available for parent search & addition
                VideoEntity(
                    id = "peppa_01",
                    title = "Peppa Pig - Muddy Puddles & Playground Fun",
                    channelName = "Peppa Official",
                    description = "Peppa and George put on their boots and jump in big muddy puddles!",
                    duration = "05:40",
                    thumbnailUrl = "https://images.unsplash.com/photo-1560807707-8cc77767d783?w=800&q=80",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4",
                    keywordTag = "peppa pig",
                    addedByParent = false,
                    viewsCount = "8.2M views",
                    uploadedTimeAgo = "1 month ago",
                    category = "Peppa Pig"
                ),
                VideoEntity(
                    id = "sci_01",
                    title = "Fun Science Experiments for Kids - DIY Volcano & Slime",
                    channelName = "SciShow Kids",
                    description = "Learn how baking soda and vinegar create an exploding colorful volcano!",
                    duration = "11:05",
                    thumbnailUrl = "https://images.unsplash.com/photo-1532094349884-543bc11b234d?w=800&q=80",
                    videoUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                    keywordTag = "science experiments",
                    addedByParent = false,
                    viewsCount = "1.1M views",
                    uploadedTimeAgo = "3 weeks ago",
                    category = "Learning"
                )
            )
            videoDao.insertVideos(initialVideos)
        }
    }
}
