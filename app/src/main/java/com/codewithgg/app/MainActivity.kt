private fun openTopic(tutorial: Tutorial, index: Int) {
    val intent = Intent(this, LearningActivity::class.java)

    intent.putExtra("course_title", tutorial.title)
    intent.putExtra("lesson_topic", tutorial.topics[index])
    intent.putExtra("lesson_index", index)
    intent.putExtra("lesson_count", tutorial.topics.size)
    intent.putExtra("youtube_url", tutorial.youtubeUrl)

    startActivity(intent)
}
