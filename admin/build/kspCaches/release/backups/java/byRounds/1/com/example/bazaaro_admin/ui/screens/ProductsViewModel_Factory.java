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
public final class ProductsViewModel_Factory implements Factory<ProductsViewModel> {
  private final Provider<AdminRepository> repositoryProvider;

  public ProductsViewModel_Factory(Provider<AdminRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ProductsViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static ProductsViewModel_Factory create(Provider<AdminRepository> repositoryProvider) {
    return new ProductsViewModel_Factory(repositoryProvider);
  }

  public static ProductsViewModel newInstance(AdminRepository repository) {
    return new ProductsViewModel(repository);
  }
}
