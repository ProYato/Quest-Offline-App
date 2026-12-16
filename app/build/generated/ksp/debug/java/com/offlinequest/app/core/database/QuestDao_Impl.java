package com.offlinequest.app.core.database;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class QuestDao_Impl implements QuestDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<QuestEntity> __insertionAdapterOfQuestEntity;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<QuestEntity> __deletionAdapterOfQuestEntity;

  private final EntityDeletionOrUpdateAdapter<QuestEntity> __updateAdapterOfQuestEntity;

  private final SharedSQLiteStatement __preparedStmtOfResetDailyQuestsIfNeeded;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public QuestDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfQuestEntity = new EntityInsertionAdapter<QuestEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `quests` (`id`,`title`,`subtitle`,`category`,`frequency`,`verificationType`,`targetValue`,`currentProgress`,`xpReward`,`coinReward`,`isCompleted`,`lastCompletedEpochDay`,`isCustom`,`iconKey`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuestEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getSubtitle());
        final String _tmp = __converters.fromQuestCategory(entity.getCategory());
        statement.bindString(4, _tmp);
        final String _tmp_1 = __converters.fromQuestFrequency(entity.getFrequency());
        statement.bindString(5, _tmp_1);
        final String _tmp_2 = __converters.fromVerificationType(entity.getVerificationType());
        statement.bindString(6, _tmp_2);
        statement.bindLong(7, entity.getTargetValue());
        statement.bindLong(8, entity.getCurrentProgress());
        statement.bindLong(9, entity.getXpReward());
        statement.bindLong(10, entity.getCoinReward());
        final int _tmp_3 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(11, _tmp_3);
        statement.bindLong(12, entity.getLastCompletedEpochDay());
        final int _tmp_4 = entity.isCustom() ? 1 : 0;
        statement.bindLong(13, _tmp_4);
        statement.bindString(14, entity.getIconKey());
      }
    };
    this.__deletionAdapterOfQuestEntity = new EntityDeletionOrUpdateAdapter<QuestEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `quests` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuestEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfQuestEntity = new EntityDeletionOrUpdateAdapter<QuestEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `quests` SET `id` = ?,`title` = ?,`subtitle` = ?,`category` = ?,`frequency` = ?,`verificationType` = ?,`targetValue` = ?,`currentProgress` = ?,`xpReward` = ?,`coinReward` = ?,`isCompleted` = ?,`lastCompletedEpochDay` = ?,`isCustom` = ?,`iconKey` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuestEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getSubtitle());
        final String _tmp = __converters.fromQuestCategory(entity.getCategory());
        statement.bindString(4, _tmp);
        final String _tmp_1 = __converters.fromQuestFrequency(entity.getFrequency());
        statement.bindString(5, _tmp_1);
        final String _tmp_2 = __converters.fromVerificationType(entity.getVerificationType());
        statement.bindString(6, _tmp_2);
        statement.bindLong(7, entity.getTargetValue());
        statement.bindLong(8, entity.getCurrentProgress());
        statement.bindLong(9, entity.getXpReward());
        statement.bindLong(10, entity.getCoinReward());
        final int _tmp_3 = entity.isCompleted() ? 1 : 0;
        statement.bindLong(11, _tmp_3);
        statement.bindLong(12, entity.getLastCompletedEpochDay());
        final int _tmp_4 = entity.isCustom() ? 1 : 0;
        statement.bindLong(13, _tmp_4);
        statement.bindString(14, entity.getIconKey());
        statement.bindLong(15, entity.getId());
      }
    };
    this.__preparedStmtOfResetDailyQuestsIfNeeded = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE quests SET isCompleted = 0, currentProgress = 0 WHERE frequency = 'DAILY' AND lastCompletedEpochDay < ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM quests";
        return _query;
      }
    };
  }

  @Override
  public Object insertAll(final List<QuestEntity> quests,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfQuestEntity.insert(quests);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insert(final QuestEntity quest, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfQuestEntity.insertAndReturnId(quest);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final QuestEntity quest, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfQuestEntity.handle(quest);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final QuestEntity quest, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfQuestEntity.handle(quest);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object resetDailyQuestsIfNeeded(final long todayEpochDay,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfResetDailyQuestsIfNeeded.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, todayEpochDay);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfResetDailyQuestsIfNeeded.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfDeleteAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<QuestEntity>> observeAllQuests() {
    final String _sql = "SELECT * FROM quests ORDER BY isCompleted ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"quests"}, new Callable<List<QuestEntity>>() {
      @Override
      @NonNull
      public List<QuestEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSubtitle = CursorUtil.getColumnIndexOrThrow(_cursor, "subtitle");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "frequency");
          final int _cursorIndexOfVerificationType = CursorUtil.getColumnIndexOrThrow(_cursor, "verificationType");
          final int _cursorIndexOfTargetValue = CursorUtil.getColumnIndexOrThrow(_cursor, "targetValue");
          final int _cursorIndexOfCurrentProgress = CursorUtil.getColumnIndexOrThrow(_cursor, "currentProgress");
          final int _cursorIndexOfXpReward = CursorUtil.getColumnIndexOrThrow(_cursor, "xpReward");
          final int _cursorIndexOfCoinReward = CursorUtil.getColumnIndexOrThrow(_cursor, "coinReward");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfLastCompletedEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedEpochDay");
          final int _cursorIndexOfIsCustom = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustom");
          final int _cursorIndexOfIconKey = CursorUtil.getColumnIndexOrThrow(_cursor, "iconKey");
          final List<QuestEntity> _result = new ArrayList<QuestEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuestEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpSubtitle;
            _tmpSubtitle = _cursor.getString(_cursorIndexOfSubtitle);
            final QuestCategory _tmpCategory;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfCategory);
            _tmpCategory = __converters.toQuestCategory(_tmp);
            final QuestFrequency _tmpFrequency;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfFrequency);
            _tmpFrequency = __converters.toQuestFrequency(_tmp_1);
            final QuestVerificationType _tmpVerificationType;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfVerificationType);
            _tmpVerificationType = __converters.toVerificationType(_tmp_2);
            final int _tmpTargetValue;
            _tmpTargetValue = _cursor.getInt(_cursorIndexOfTargetValue);
            final int _tmpCurrentProgress;
            _tmpCurrentProgress = _cursor.getInt(_cursorIndexOfCurrentProgress);
            final int _tmpXpReward;
            _tmpXpReward = _cursor.getInt(_cursorIndexOfXpReward);
            final int _tmpCoinReward;
            _tmpCoinReward = _cursor.getInt(_cursorIndexOfCoinReward);
            final boolean _tmpIsCompleted;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_3 != 0;
            final long _tmpLastCompletedEpochDay;
            _tmpLastCompletedEpochDay = _cursor.getLong(_cursorIndexOfLastCompletedEpochDay);
            final boolean _tmpIsCustom;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsCustom);
            _tmpIsCustom = _tmp_4 != 0;
            final String _tmpIconKey;
            _tmpIconKey = _cursor.getString(_cursorIndexOfIconKey);
            _item = new QuestEntity(_tmpId,_tmpTitle,_tmpSubtitle,_tmpCategory,_tmpFrequency,_tmpVerificationType,_tmpTargetValue,_tmpCurrentProgress,_tmpXpReward,_tmpCoinReward,_tmpIsCompleted,_tmpLastCompletedEpochDay,_tmpIsCustom,_tmpIconKey);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllQuestsOnce(final Continuation<? super List<QuestEntity>> $completion) {
    final String _sql = "SELECT * FROM quests";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<QuestEntity>>() {
      @Override
      @NonNull
      public List<QuestEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSubtitle = CursorUtil.getColumnIndexOrThrow(_cursor, "subtitle");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "frequency");
          final int _cursorIndexOfVerificationType = CursorUtil.getColumnIndexOrThrow(_cursor, "verificationType");
          final int _cursorIndexOfTargetValue = CursorUtil.getColumnIndexOrThrow(_cursor, "targetValue");
          final int _cursorIndexOfCurrentProgress = CursorUtil.getColumnIndexOrThrow(_cursor, "currentProgress");
          final int _cursorIndexOfXpReward = CursorUtil.getColumnIndexOrThrow(_cursor, "xpReward");
          final int _cursorIndexOfCoinReward = CursorUtil.getColumnIndexOrThrow(_cursor, "coinReward");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfLastCompletedEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedEpochDay");
          final int _cursorIndexOfIsCustom = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustom");
          final int _cursorIndexOfIconKey = CursorUtil.getColumnIndexOrThrow(_cursor, "iconKey");
          final List<QuestEntity> _result = new ArrayList<QuestEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuestEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpSubtitle;
            _tmpSubtitle = _cursor.getString(_cursorIndexOfSubtitle);
            final QuestCategory _tmpCategory;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfCategory);
            _tmpCategory = __converters.toQuestCategory(_tmp);
            final QuestFrequency _tmpFrequency;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfFrequency);
            _tmpFrequency = __converters.toQuestFrequency(_tmp_1);
            final QuestVerificationType _tmpVerificationType;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfVerificationType);
            _tmpVerificationType = __converters.toVerificationType(_tmp_2);
            final int _tmpTargetValue;
            _tmpTargetValue = _cursor.getInt(_cursorIndexOfTargetValue);
            final int _tmpCurrentProgress;
            _tmpCurrentProgress = _cursor.getInt(_cursorIndexOfCurrentProgress);
            final int _tmpXpReward;
            _tmpXpReward = _cursor.getInt(_cursorIndexOfXpReward);
            final int _tmpCoinReward;
            _tmpCoinReward = _cursor.getInt(_cursorIndexOfCoinReward);
            final boolean _tmpIsCompleted;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_3 != 0;
            final long _tmpLastCompletedEpochDay;
            _tmpLastCompletedEpochDay = _cursor.getLong(_cursorIndexOfLastCompletedEpochDay);
            final boolean _tmpIsCustom;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsCustom);
            _tmpIsCustom = _tmp_4 != 0;
            final String _tmpIconKey;
            _tmpIconKey = _cursor.getString(_cursorIndexOfIconKey);
            _item = new QuestEntity(_tmpId,_tmpTitle,_tmpSubtitle,_tmpCategory,_tmpFrequency,_tmpVerificationType,_tmpTargetValue,_tmpCurrentProgress,_tmpXpReward,_tmpCoinReward,_tmpIsCompleted,_tmpLastCompletedEpochDay,_tmpIsCustom,_tmpIconKey);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getQuestById(final long id, final Continuation<? super QuestEntity> $completion) {
    final String _sql = "SELECT * FROM quests WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<QuestEntity>() {
      @Override
      @Nullable
      public QuestEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSubtitle = CursorUtil.getColumnIndexOrThrow(_cursor, "subtitle");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfFrequency = CursorUtil.getColumnIndexOrThrow(_cursor, "frequency");
          final int _cursorIndexOfVerificationType = CursorUtil.getColumnIndexOrThrow(_cursor, "verificationType");
          final int _cursorIndexOfTargetValue = CursorUtil.getColumnIndexOrThrow(_cursor, "targetValue");
          final int _cursorIndexOfCurrentProgress = CursorUtil.getColumnIndexOrThrow(_cursor, "currentProgress");
          final int _cursorIndexOfXpReward = CursorUtil.getColumnIndexOrThrow(_cursor, "xpReward");
          final int _cursorIndexOfCoinReward = CursorUtil.getColumnIndexOrThrow(_cursor, "coinReward");
          final int _cursorIndexOfIsCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompleted");
          final int _cursorIndexOfLastCompletedEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedEpochDay");
          final int _cursorIndexOfIsCustom = CursorUtil.getColumnIndexOrThrow(_cursor, "isCustom");
          final int _cursorIndexOfIconKey = CursorUtil.getColumnIndexOrThrow(_cursor, "iconKey");
          final QuestEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpSubtitle;
            _tmpSubtitle = _cursor.getString(_cursorIndexOfSubtitle);
            final QuestCategory _tmpCategory;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfCategory);
            _tmpCategory = __converters.toQuestCategory(_tmp);
            final QuestFrequency _tmpFrequency;
            final String _tmp_1;
            _tmp_1 = _cursor.getString(_cursorIndexOfFrequency);
            _tmpFrequency = __converters.toQuestFrequency(_tmp_1);
            final QuestVerificationType _tmpVerificationType;
            final String _tmp_2;
            _tmp_2 = _cursor.getString(_cursorIndexOfVerificationType);
            _tmpVerificationType = __converters.toVerificationType(_tmp_2);
            final int _tmpTargetValue;
            _tmpTargetValue = _cursor.getInt(_cursorIndexOfTargetValue);
            final int _tmpCurrentProgress;
            _tmpCurrentProgress = _cursor.getInt(_cursorIndexOfCurrentProgress);
            final int _tmpXpReward;
            _tmpXpReward = _cursor.getInt(_cursorIndexOfXpReward);
            final int _tmpCoinReward;
            _tmpCoinReward = _cursor.getInt(_cursorIndexOfCoinReward);
            final boolean _tmpIsCompleted;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsCompleted);
            _tmpIsCompleted = _tmp_3 != 0;
            final long _tmpLastCompletedEpochDay;
            _tmpLastCompletedEpochDay = _cursor.getLong(_cursorIndexOfLastCompletedEpochDay);
            final boolean _tmpIsCustom;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsCustom);
            _tmpIsCustom = _tmp_4 != 0;
            final String _tmpIconKey;
            _tmpIconKey = _cursor.getString(_cursorIndexOfIconKey);
            _result = new QuestEntity(_tmpId,_tmpTitle,_tmpSubtitle,_tmpCategory,_tmpFrequency,_tmpVerificationType,_tmpTargetValue,_tmpCurrentProgress,_tmpXpReward,_tmpCoinReward,_tmpIsCompleted,_tmpLastCompletedEpochDay,_tmpIsCustom,_tmpIconKey);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
