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
public final class OrdersViewModel_Factory implements Factory<OrdersViewModel> {
  private final Provider<AdminRepository> repositoryProvider;

  public OrdersViewModel_Factory(Provider<AdminRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public OrdersViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static OrdersViewModel_Factory create(Provider<AdminRepository> repositoryProvider) {
    return new OrdersViewModel_Factory(repositoryProvider);
  }

  public static OrdersViewModel newInstance(AdminRepository repository) {
    return new OrdersViewModel(repository);
  }
}
