package id.ac.polbeng.srinabiha.githubrequest

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import id.ac.polbeng.srinabiha.githubrequest.databinding.ActivityMainBinding
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Response
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val client = OkHttpClient()
    private val request = OkHttpRequest(client)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnGetInfo.setOnClickListener {
            val loginID = binding.tvSearch.text.toString()
            if (loginID.isEmpty()) {
                Toast.makeText(
                    applicationContext,
                    "Silakan masukkan username GitHub Anda!",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val url = "https://api.github.com/users/$loginID"
                fetchGitHubInfo(url)
            }
        }
    }

    private fun fetchGitHubInfo(strURL: String) {
        request.GET(strURL, object : Callback {
            override fun onResponse(call: Call, response: Response) {
                val responseData = response.body?.string()
                println("Request Successful!!")
                println(responseData)
                runOnUiThread {
                    try {
                        if (responseData != null) {
                            val userObject = JSONObject(responseData)
                            val id = userObject.optString("id", "-")
                            val name = userObject.optString("name", "-")
                            val url = userObject.optString("url", "-")
                            val blog = userObject.optString("blog", "-")
                            val bio = userObject.optString("bio", "-")
                            val company = userObject.optString("company", "-")

                            binding.tvUserInfo.text =
                                "$id\n$name\n$url\n$blog\n$bio\n$company"
                        }
                    } catch (e: JSONException) {
                        e.printStackTrace()
                    }
                }
            }

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(applicationContext, "Gagal mengambil data!", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    override fun onResume() {
        super.onResume()
        binding.tvSearch.setText("")
        binding.tvSearch.hint = "Enter GitHub username"
    }
}
