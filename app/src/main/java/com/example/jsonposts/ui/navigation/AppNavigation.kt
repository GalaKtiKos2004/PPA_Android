package com.example.jsonposts.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.jsonposts.ui.postdetail.PostDetailScreen
import com.example.jsonposts.ui.posts.PostListScreen

object Screen {
    const val POST_LIST = "post_list"
    const val POST_DETAIL = "post_detail/{postId}"
    fun postDetail(id: Int) = "post_detail/$id"
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Screen.POST_LIST) {
        composable(Screen.POST_LIST) {
            PostListScreen(onPostClick = { nav.navigate(Screen.postDetail(it)) })
        }
        composable(
            route = Screen.POST_DETAIL,
            arguments = listOf(navArgument("postId") { type = NavType.IntType })
        ) {
            PostDetailScreen(onBack = { nav.popBackStack() })
        }
    }
}
