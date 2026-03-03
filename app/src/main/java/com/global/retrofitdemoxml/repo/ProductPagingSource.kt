package com.global.retrofitdemoxml.repo

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.global.retrofitdemoxml.apiservice.ApiService
import com.global.retrofitdemoxml.model.Product
import retrofit2.HttpException
import java.io.IOException

class ProductPagingSource(private val apiService: ApiService) : PagingSource<Int, Product>(){
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        return try {
            val currentPage = params.key ?: 0
            // Using skip = page * limit to calculate offset for the API
            val response = apiService.getProducts(limit = params.loadSize, skip = currentPage * params.loadSize)
            println("RESPONSE== " +response.toString())
            LoadResult.Page(
                data = response.products,
                prevKey = if (currentPage == 0) null else currentPage - 1,
                nextKey = if (response.products.isEmpty()) null else currentPage + 1
            )
        }
        catch (e: IOException) {
            // This usually means a network failure
            LoadResult.Error(Exception("No Internet Connection"))
        }
        catch (e: Exception) {
            if (e is HttpException && e.code() == 401) {
                // Trigger a "Session Expired" event
                // In a real app, you'd use a SharedFlow to tell the Activity to logout
            }
            println("RESPONSE== " +e.message)
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}