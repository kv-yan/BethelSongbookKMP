package am.bethel.application.list.presentation.di

import am.bethel.application.list.presentation.ListViewModel
import org.koin.dsl.module

val listPresentationModule = module {
    single { ListViewModel(
        songRepository = get(),
        settingsRepository = get(),
        searchSongByTextUseCase = get()
    ) }
}