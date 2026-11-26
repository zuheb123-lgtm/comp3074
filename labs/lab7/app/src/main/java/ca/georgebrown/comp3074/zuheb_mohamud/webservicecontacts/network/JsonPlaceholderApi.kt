package ca.georgebrown.comp3074.zuheb_mohamud.webservicecontacts.network

import ca.georgebrown.comp3074.zuheb_mohamud.webservicecontacts.model.User
import retrofit2.http.GET
import retrofit2.http.Path

// the endpoints we use from jsonplaceholder
interface JsonPlaceholderApi {

    // gets all the users
    @GET("users")
    suspend fun getUsers(): List<User>

    // gets one user by id
    @GET("users/{id}")
    suspend fun getUser(@Path("id") id: Int): User
}
