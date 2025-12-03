package modules;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import helpers.CourseHelper;
import helpers.ScoreHelper;
import helpers.SoapHelper;
import helpers.UserHelper;
import services.CourseService;
import services.ScoreService;
import services.UserService;

public class ServiceModule extends AbstractModule {

  @Provides
  @Singleton
  public UserService getUserService() {
    return new UserService();
  }

  @Provides
  @Singleton
  public CourseService getCourseService() {
    return new CourseService();
  }

  @Provides
  @Singleton
  public ScoreService getScoreService() {
    return new ScoreService();
  }

  @Provides
  @Singleton
  public UserHelper getUserHelper() {
    return new UserHelper();
  }

  @Provides
  @Singleton
  public CourseHelper getCourseHelper() {
    return new CourseHelper();
  }

  @Provides
  @Singleton
  public ScoreHelper getScoreHelper() {
    return new ScoreHelper();
  }

  @Provides
  @Singleton
  public SoapHelper getSoapHelper() {
    return new SoapHelper();
  }
}
