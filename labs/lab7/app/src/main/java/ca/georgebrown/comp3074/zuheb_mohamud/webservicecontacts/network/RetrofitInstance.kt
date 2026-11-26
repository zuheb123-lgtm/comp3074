package ca.georgebrown.comp3074.zuheb_mohamud.webservicecontacts.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// one retrofit setup for the whole app
object RetrofitInstance {

    // has to end with a / or retrofit complains
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    // lazy so it only gets built the first time we use it
    val api: JsonPlaceholderApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JsonPlaceholderApi::class.java)
    }
}
