package com.example.myapplication.ui.home

import androidx.paging.PagingSource
import com.example.myapplication.data.Todo
import com.example.myapplication.domain.model.TodoPage
import com.example.myapplication.domain.usecase.GetTodosPageUseCase
import com.example.myapplication.testutil.FakeAuthRepository
import com.example.myapplication.testutil.FakeTodoRepository
import com.example.myapplication.testutil.todo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class TodoPagingSourceTest {

    private fun source(repo: FakeTodoRepository) =
        TodoPagingSource(GetTodosPageUseCase(repo, FakeAuthRepository()))

    private fun refresh(size: Int) =
        PagingSource.LoadParams.Refresh<Int>(key = null, loadSize = size, placeholdersEnabled = false)

    @Test
    fun load_whenMoreDataExists_computesNextKey() = runTest {
        val repo = FakeTodoRepository(
            Result.success(TodoPage(listOf(todo(1), todo(2)), total = 5, offset = 0))
        )

        val page = assertIs<PagingSource.LoadResult.Page<Int, Todo>>(source(repo).load(refresh(2)))

        assertEquals(2, page.data.size)
        assertEquals(2, page.nextKey)
        assertNull(page.prevKey)
    }

    @Test
    fun load_onLastPage_nextKeyIsNull() = runTest {
        val repo = FakeTodoRepository(
            Result.success(TodoPage(listOf(todo(1), todo(2)), total = 2, offset = 0))
        )

        val page = assertIs<PagingSource.LoadResult.Page<Int, Todo>>(source(repo).load(refresh(2)))

        assertNull(page.nextKey)
    }

    @Test
    fun load_onFailure_returnsLoadResultError() = runTest {
        val failure = IllegalStateException("no network")
        val repo = FakeTodoRepository(Result.failure(failure))

        val result = source(repo).load(refresh(2))

        assertEquals(failure, assertIs<PagingSource.LoadResult.Error<Int, Todo>>(result).throwable)
    }

    @Test
    fun load_withoutKey_startsFromOffsetZero() = runTest {
        val repo = FakeTodoRepository()
        source(repo).load(refresh(40))

        assertEquals(40, repo.calls.single().first)
        assertEquals(0, repo.calls.single().second)
    }

    @Test
    fun getRefreshKey_isNull_soRefreshStartsFromTheBeginning() {
        val state = androidx.paging.PagingState<Int, Todo>(
            pages = emptyList(), anchorPosition = null,
            config = androidx.paging.PagingConfig(pageSize = 20), leadingPlaceholderCount = 0
        )
        assertNull(source(FakeTodoRepository()).getRefreshKey(state))
    }
}