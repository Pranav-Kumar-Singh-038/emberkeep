package com.habitrpg.android.emberkeep.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.Strictness;
import com.google.gson.reflect.TypeToken;
import com.habitrpg.android.emberkeep.helpers.FirebasePerformanceMonitor;
import com.habitrpg.android.emberkeep.helpers.PerformanceMonitor;
import com.habitrpg.android.emberkeep.models.Achievement;
import com.habitrpg.android.emberkeep.models.ContentResult;
import com.habitrpg.android.emberkeep.models.FAQArticle;
import com.habitrpg.android.emberkeep.models.Skill;
import com.habitrpg.android.emberkeep.models.SpriteSubstitutionContext;
import com.habitrpg.android.emberkeep.models.Tag;
import com.habitrpg.android.emberkeep.models.TutorialStep;
import com.habitrpg.android.emberkeep.models.WorldState;
import com.habitrpg.android.emberkeep.models.inventory.Customization;
import com.habitrpg.android.emberkeep.models.inventory.Equipment;
import com.habitrpg.android.emberkeep.models.inventory.Quest;
import com.habitrpg.android.emberkeep.models.inventory.QuestCollect;
import com.habitrpg.android.emberkeep.models.inventory.QuestDropItem;
import com.habitrpg.android.emberkeep.models.invitations.InviteResponse;
import com.habitrpg.android.emberkeep.models.members.Member;
import com.habitrpg.android.emberkeep.models.social.Challenge;
import com.habitrpg.android.emberkeep.models.social.ChatMessage;
import com.habitrpg.android.emberkeep.models.social.FindUsernameResult;
import com.habitrpg.android.emberkeep.models.social.Group;
import com.habitrpg.android.emberkeep.models.tasks.GroupAssignedDetails;
import com.habitrpg.android.emberkeep.models.tasks.Task;
import com.habitrpg.android.emberkeep.models.tasks.TaskList;
import com.habitrpg.android.emberkeep.models.user.Gear;
import com.habitrpg.android.emberkeep.models.user.OwnedEquipment;
import com.habitrpg.android.emberkeep.models.user.OwnedItem;
import com.habitrpg.android.emberkeep.models.user.OwnedMount;
import com.habitrpg.android.emberkeep.models.user.OwnedPet;
import com.habitrpg.android.emberkeep.models.user.Purchases;
import com.habitrpg.android.emberkeep.models.user.User;
import com.habitrpg.android.emberkeep.models.user.auth.SocialAuthentication;
import com.habitrpg.android.emberkeep.utils.AchievementListDeserializer;
import com.habitrpg.android.emberkeep.utils.AssignedDetailsDeserializer;
import com.habitrpg.android.emberkeep.utils.BooleanAsIntAdapter;
import com.habitrpg.android.emberkeep.utils.ChallengeDeserializer;
import com.habitrpg.android.emberkeep.utils.ChallengeListDeserializer;
import com.habitrpg.android.emberkeep.utils.ChatMessageDeserializer;
import com.habitrpg.android.emberkeep.utils.ContentDeserializer;
import com.habitrpg.android.emberkeep.utils.CustomizationDeserializer;
import com.habitrpg.android.emberkeep.utils.DateDeserializer;
import com.habitrpg.android.emberkeep.utils.EquipmentListDeserializer;
import com.habitrpg.android.emberkeep.utils.FAQArticleListDeserilializer;
import com.habitrpg.android.emberkeep.utils.FeedResponseDeserializer;
import com.habitrpg.android.emberkeep.utils.FindUsernameResultDeserializer;
import com.habitrpg.android.emberkeep.utils.GroupSerialization;
import com.habitrpg.android.emberkeep.utils.InviteResponseDeserializer;
import com.habitrpg.android.emberkeep.utils.MemberSerialization;
import com.habitrpg.android.emberkeep.utils.NotificationDeserializer;
import com.habitrpg.android.emberkeep.utils.OwnedEquipmentListDeserializer;
import com.habitrpg.android.emberkeep.utils.OwnedItemListDeserializer;
import com.habitrpg.android.emberkeep.utils.OwnedMountListDeserializer;
import com.habitrpg.android.emberkeep.utils.OwnedPetListDeserializer;
import com.habitrpg.android.emberkeep.utils.PurchasedDeserializer;
import com.habitrpg.android.emberkeep.utils.QuestCollectDeserializer;
import com.habitrpg.android.emberkeep.utils.QuestDeserializer;
import com.habitrpg.android.emberkeep.utils.QuestDropItemsListSerialization;
import com.habitrpg.android.emberkeep.utils.SkillDeserializer;
import com.habitrpg.android.emberkeep.utils.SocialAuthenticationDeserializer;
import com.habitrpg.android.emberkeep.utils.SpriteSubstitutionContextListDeserializer;
import com.habitrpg.android.emberkeep.utils.TaskListDeserializer;
import com.habitrpg.android.emberkeep.utils.TaskSerializer;
import com.habitrpg.android.emberkeep.utils.TaskTagDeserializer;
import com.habitrpg.android.emberkeep.utils.TutorialStepListDeserializer;
import com.habitrpg.android.emberkeep.utils.UserDeserializer;
import com.habitrpg.android.emberkeep.utils.WorldStateSerialization;
import com.habitrpg.common.emberkeep.models.Notification;
import com.habitrpg.shared.emberkeep.models.responses.FeedResponse;

import java.lang.reflect.Type;
import java.util.Date;
import java.util.List;

import io.realm.RealmList;
import retrofit2.converter.gson.GsonConverterFactory;

public class GSonFactoryCreator {

    public static Gson createGson() {
        return createGson(new FirebasePerformanceMonitor());
    }

    public static Gson createGson(PerformanceMonitor performanceMonitor) {
        Type skillListType = new TypeToken<List<Skill>>() {
        }.getType();
        Type taskTagClassListType = new TypeToken<RealmList<Tag>>() {
        }.getType();
        Type customizationListType = new TypeToken<RealmList<Customization>>() {
        }.getType();
        Type tutorialStepListType = new TypeToken<RealmList<TutorialStep>>() {
        }.getType();
        Type faqArticleListType = new TypeToken<RealmList<FAQArticle>>() {
        }.getType();
        Type itemDataListType = new TypeToken<RealmList<Equipment>>() {
        }.getType();
        Type questCollectListType = new TypeToken<RealmList<QuestCollect>>() {
        }.getType();
        Type spriteSubstitutionContextListType = new TypeToken<RealmList<SpriteSubstitutionContext>>() {
        }.getType();
        Type challengeListType = new TypeToken<List<Challenge>>() {
        }.getType();
        Type challengeRealmListType = new TypeToken<RealmList<Challenge>>() {
        }.getType();
        Type questDropItemListType = new TypeToken<RealmList<QuestDropItem>>() {
        }.getType();
        Type ownedItemListType = new TypeToken<RealmList<OwnedItem>>() {
        }.getType();
        Type ownedEquipmentListType = new TypeToken<RealmList<OwnedEquipment>>() {
        }.getType();
        Type ownedPetListType = new TypeToken<RealmList<OwnedPet>>() {
        }.getType();
        Type ownedMountListType = new TypeToken<RealmList<OwnedMount>>() {
        }.getType();
        Type achievementsListType = new TypeToken<List<Achievement>>() {
        }.getType();
        Type assignedDetailsListType = new TypeToken<RealmList<GroupAssignedDetails>>() {
        }.getType();

        return new GsonBuilder()
                .registerTypeAdapter(taskTagClassListType, new TaskTagDeserializer())
                .registerTypeAdapter(Boolean.class, new BooleanAsIntAdapter())
                .registerTypeAdapter(boolean.class, new BooleanAsIntAdapter())
                .registerTypeAdapter(skillListType, new SkillDeserializer())
                .registerTypeAdapter(TaskList.class, new TaskListDeserializer(performanceMonitor))
                .registerTypeAdapter(Purchases.class, new PurchasedDeserializer())
                .registerTypeAdapter(customizationListType, new CustomizationDeserializer())
                .registerTypeAdapter(tutorialStepListType, new TutorialStepListDeserializer())
                .registerTypeAdapter(faqArticleListType, new FAQArticleListDeserilializer())
                .registerTypeAdapter(Group.class, new GroupSerialization())
                .registerTypeAdapter(Date.class, new DateDeserializer())
                .registerTypeAdapter(itemDataListType, new EquipmentListDeserializer())
                .registerTypeAdapter(ChatMessage.class, new ChatMessageDeserializer())
                .registerTypeAdapter(Task.class, new TaskSerializer())
                .registerTypeAdapter(ContentResult.class, new ContentDeserializer(performanceMonitor))
                .registerTypeAdapter(FeedResponse.class, new FeedResponseDeserializer())
                .registerTypeAdapter(Challenge.class, new ChallengeDeserializer())
                .registerTypeAdapter(User.class, new UserDeserializer(performanceMonitor))
                .registerTypeAdapter(questCollectListType, new QuestCollectDeserializer())
                .registerTypeAdapter(challengeListType, new ChallengeListDeserializer())
                .registerTypeAdapter(challengeRealmListType, new ChallengeListDeserializer())
                .registerTypeAdapter(questDropItemListType, new QuestDropItemsListSerialization())
                .registerTypeAdapter(ownedItemListType, new OwnedItemListDeserializer())
                .registerTypeAdapter(ownedPetListType, new OwnedPetListDeserializer())
                .registerTypeAdapter(ownedEquipmentListType, new OwnedEquipmentListDeserializer())
                .registerTypeAdapter(ownedMountListType, new OwnedMountListDeserializer())
                .registerTypeAdapter(achievementsListType, new AchievementListDeserializer())
                .registerTypeAdapter(assignedDetailsListType, new AssignedDetailsDeserializer())
                .registerTypeAdapter(Quest.class, new QuestDeserializer())
                .registerTypeAdapter(Member.class, new MemberSerialization())
                .registerTypeAdapter(InviteResponse.class, new InviteResponseDeserializer())
                .registerTypeAdapter(WorldState.class, new WorldStateSerialization())
                .registerTypeAdapter(FindUsernameResult.class, new FindUsernameResultDeserializer())
                .registerTypeAdapter(Notification.class, new NotificationDeserializer())
                .registerTypeAdapter(SocialAuthentication.class, new SocialAuthenticationDeserializer())
                .registerTypeAdapter(spriteSubstitutionContextListType, new SpriteSubstitutionContextListDeserializer())
                .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                .serializeNulls()
                .setStrictness(Strictness.LENIENT)
                .create();
    }

    public static GsonConverterFactory create() {
        return GsonConverterFactory.create(createGson());
    }

    public static GsonConverterFactory create(PerformanceMonitor performanceMonitor) {
        return GsonConverterFactory.create(createGson(performanceMonitor));
    }
}
