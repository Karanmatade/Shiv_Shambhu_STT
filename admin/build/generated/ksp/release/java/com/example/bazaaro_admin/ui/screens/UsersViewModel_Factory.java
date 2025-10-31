package com.example.bazaaro_admin.ui.screens;

import com.example.bazaaro_admin.data.repository.AdminRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast"
})
public final class UsersViewModel_Factory implements Factory<UsersViewModel> {
  private final Provider<AdminRepository> repositoryProvider;

  public UsersViewModel_Factory(Provider<AdminRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public UsersViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static UsersViewModel_Factory create(Provider<AdminRepository> repositoryProvider) {
    return new UsersViewModel_Factory(repositoryProvider);
  }

  public static UsersViewModel newInstance(AdminRepository repository) {
    return new UsersViewModel(repository);
  }
}
