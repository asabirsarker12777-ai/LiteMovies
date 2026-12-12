package com.lite.movies

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {

    // TODO: nijer GitHub raw link ekhane boshao. Format: [{"title":"Name","url":"https://..."}]
    private val listUrl = "https://raw.githubusercontent.com/asabirsarker12777-ai/LiteMovies/main/movies.json"

    private val titles = ArrayList<String>()
    private val urls = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val list = ListView(this)
        list.setBackgroundColor(Color.BLACK)
        list.divider = null
        val adapter = object : ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, titles) {
            override fun getView(position: Int, convertView: android.view.View?, parent: android.view.ViewGroup): android.view.View {
                val v = super.getView(position, convertView, parent) as android.widget.TextView
                v.setTextColor(Color.WHITE)
                v.textSize = 22f
                v.setPadding(48, 36, 48, 36)
                return v
            }
        }
        list.adapter = adapter
        list.setSelector(android.R.color.darker_gray)
        list.setOnItemClickListener { _, _, pos, _ ->
            startActivity(Intent(this, PlayerActivity::class.java)
                .putExtra("url", urls[pos]).putExtra("title", titles[pos]))
        }
        setContentView(list)

        Thread {
            val loaded = try {
                val c = URL(listUrl).openConnection() as HttpURLConnection
                c.connectTimeout = 8000; c.readTimeout = 8000
                val arr = JSONArray(c.inputStream.bufferedReader().readText())
                (0 until arr.length()).map { arr.getJSONObject(it).let { o -> o.getString("title") to o.getString("url") } }
            } catch (e: Exception) {
                null
            }
            runOnUiThread {
                titles.clear(); urls.clear()
                if (loaded.isNullOrEmpty()) {
                    // Fallback: open-license sample (Blender Foundation)
                    titles.add("Big Buck Bunny (sample)")
                    urls.add("https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4")
                    Toast.makeText(this, "List load hoy nai, sample dekhano hocche", Toast.LENGTH_LONG).show()
                } else {
                    loaded.forEach { titles.add(it.first); urls.add(it.second) }
                }
                adapter.notifyDataSetChanged()
                list.requestFocus()
            }
        }.start()
    }
}
