package com.example.myapplication.ui.home

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.myapplication.data.Todo
import com.example.myapplication.domain.usecase.GetTodosPageUseCase

class TodoPagingSource(
    private val getTodosPage: GetTodosPageUseCase
) : PagingSource<Int, Todo>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Todo> {
        val offset = params.key ?: 0
        return getTodosPage(limit = params.loadSize, offset = offset).fold(
            onSuccess = { page ->
                LoadResult.Page(
                    data = page.items,
                    prevKey = null,   // вгору не довантажуємо
                    nextKey = if (page.hasMore && page.items.isNotEmpty()) {
                        offset + page.items.size
                    } else null       // null означає, що даних більше немає
                )
            },
            onFailure = { error -> LoadResult.Error(error) }
        )
    }

    override fun getRefreshKey(state: PagingState<Int, Todo>): Int? = null
}