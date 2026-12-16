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
public final class RoutineTaskDao_Impl implements RoutineTaskDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<RoutineTaskEntity> __insertionAdapterOfRoutineTaskEntity;

  private final EntityDeletionOrUpdateAdapter<RoutineTaskEntity> __deletionAdapterOfRoutineTaskEntity;

  private final SharedSQLiteStatement __preparedStmtOfResetDailyRoutinesIfNeeded;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public RoutineTaskDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfRoutineTaskEntity = new EntityInsertionAdapter<RoutineTaskEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `routine_tasks` (`id`,`title`,`note`,`hour`,`minute`,`daysOfWeekMask`,`notifyWithBot`,`isEnabled`,`isCompletedToday`,`lastCompletedEpochDay`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RoutineTaskEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getNote());
        statement.bindLong(4, entity.getHour());
        statement.bindLong(5, entity.getMinute());
        statement.bindLong(6, entity.getDaysOfWeekMask());
        final int _tmp = entity.getNotifyWithBot() ? 1 : 0;
        statement.bindLong(7, _tmp);
        final int _tmp_1 = entity.isEnabled() ? 1 : 0;
        statement.bindLong(8, _tmp_1);
        final int _tmp_2 = entity.isCompletedToday() ? 1 : 0;
        statement.bindLong(9, _tmp_2);
        statement.bindLong(10, entity.getLastCompletedEpochDay());
      }
    };
    this.__deletionAdapterOfRoutineTaskEntity = new EntityDeletionOrUpdateAdapter<RoutineTaskEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `routine_tasks` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RoutineTaskEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__preparedStmtOfResetDailyRoutinesIfNeeded = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE routine_tasks SET isCompletedToday = 0 WHERE lastCompletedEpochDay < ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM routine_tasks";
        return _query;
      }
    };
  }

  @Override
  public Object upsert(final RoutineTaskEntity task, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfRoutineTaskEntity.insertAndReturnId(task);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<RoutineTaskEntity> tasks,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfRoutineTaskEntity.insert(tasks);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final RoutineTaskEntity task, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfRoutineTaskEntity.handle(task);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object resetDailyRoutinesIfNeeded(final long todayEpochDay,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfResetDailyRoutinesIfNeeded.acquire();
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
          __preparedStmtOfResetDailyRoutinesIfNeeded.release(_stmt);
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
  public Flow<List<RoutineTaskEntity>> observeAllRoutines() {
    final String _sql = "SELECT * FROM routine_tasks ORDER BY hour ASC, minute ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"routine_tasks"}, new Callable<List<RoutineTaskEntity>>() {
      @Override
      @NonNull
      public List<RoutineTaskEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfHour = CursorUtil.getColumnIndexOrThrow(_cursor, "hour");
          final int _cursorIndexOfMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "minute");
          final int _cursorIndexOfDaysOfWeekMask = CursorUtil.getColumnIndexOrThrow(_cursor, "daysOfWeekMask");
          final int _cursorIndexOfNotifyWithBot = CursorUtil.getColumnIndexOrThrow(_cursor, "notifyWithBot");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfIsCompletedToday = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompletedToday");
          final int _cursorIndexOfLastCompletedEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedEpochDay");
          final List<RoutineTaskEntity> _result = new ArrayList<RoutineTaskEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RoutineTaskEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final int _tmpHour;
            _tmpHour = _cursor.getInt(_cursorIndexOfHour);
            final int _tmpMinute;
            _tmpMinute = _cursor.getInt(_cursorIndexOfMinute);
            final int _tmpDaysOfWeekMask;
            _tmpDaysOfWeekMask = _cursor.getInt(_cursorIndexOfDaysOfWeekMask);
            final boolean _tmpNotifyWithBot;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfNotifyWithBot);
            _tmpNotifyWithBot = _tmp != 0;
            final boolean _tmpIsEnabled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp_1 != 0;
            final boolean _tmpIsCompletedToday;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsCompletedToday);
            _tmpIsCompletedToday = _tmp_2 != 0;
            final long _tmpLastCompletedEpochDay;
            _tmpLastCompletedEpochDay = _cursor.getLong(_cursorIndexOfLastCompletedEpochDay);
            _item = new RoutineTaskEntity(_tmpId,_tmpTitle,_tmpNote,_tmpHour,_tmpMinute,_tmpDaysOfWeekMask,_tmpNotifyWithBot,_tmpIsEnabled,_tmpIsCompletedToday,_tmpLastCompletedEpochDay);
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
  public Object getAllOnce(final Continuation<? super List<RoutineTaskEntity>> $completion) {
    final String _sql = "SELECT * FROM routine_tasks";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<RoutineTaskEntity>>() {
      @Override
      @NonNull
      public List<RoutineTaskEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfHour = CursorUtil.getColumnIndexOrThrow(_cursor, "hour");
          final int _cursorIndexOfMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "minute");
          final int _cursorIndexOfDaysOfWeekMask = CursorUtil.getColumnIndexOrThrow(_cursor, "daysOfWeekMask");
          final int _cursorIndexOfNotifyWithBot = CursorUtil.getColumnIndexOrThrow(_cursor, "notifyWithBot");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfIsCompletedToday = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompletedToday");
          final int _cursorIndexOfLastCompletedEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedEpochDay");
          final List<RoutineTaskEntity> _result = new ArrayList<RoutineTaskEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RoutineTaskEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final int _tmpHour;
            _tmpHour = _cursor.getInt(_cursorIndexOfHour);
            final int _tmpMinute;
            _tmpMinute = _cursor.getInt(_cursorIndexOfMinute);
            final int _tmpDaysOfWeekMask;
            _tmpDaysOfWeekMask = _cursor.getInt(_cursorIndexOfDaysOfWeekMask);
            final boolean _tmpNotifyWithBot;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfNotifyWithBot);
            _tmpNotifyWithBot = _tmp != 0;
            final boolean _tmpIsEnabled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp_1 != 0;
            final boolean _tmpIsCompletedToday;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsCompletedToday);
            _tmpIsCompletedToday = _tmp_2 != 0;
            final long _tmpLastCompletedEpochDay;
            _tmpLastCompletedEpochDay = _cursor.getLong(_cursorIndexOfLastCompletedEpochDay);
            _item = new RoutineTaskEntity(_tmpId,_tmpTitle,_tmpNote,_tmpHour,_tmpMinute,_tmpDaysOfWeekMask,_tmpNotifyWithBot,_tmpIsEnabled,_tmpIsCompletedToday,_tmpLastCompletedEpochDay);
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
  public Object getById(final long id, final Continuation<? super RoutineTaskEntity> $completion) {
    final String _sql = "SELECT * FROM routine_tasks WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<RoutineTaskEntity>() {
      @Override
      @Nullable
      public RoutineTaskEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfNote = CursorUtil.getColumnIndexOrThrow(_cursor, "note");
          final int _cursorIndexOfHour = CursorUtil.getColumnIndexOrThrow(_cursor, "hour");
          final int _cursorIndexOfMinute = CursorUtil.getColumnIndexOrThrow(_cursor, "minute");
          final int _cursorIndexOfDaysOfWeekMask = CursorUtil.getColumnIndexOrThrow(_cursor, "daysOfWeekMask");
          final int _cursorIndexOfNotifyWithBot = CursorUtil.getColumnIndexOrThrow(_cursor, "notifyWithBot");
          final int _cursorIndexOfIsEnabled = CursorUtil.getColumnIndexOrThrow(_cursor, "isEnabled");
          final int _cursorIndexOfIsCompletedToday = CursorUtil.getColumnIndexOrThrow(_cursor, "isCompletedToday");
          final int _cursorIndexOfLastCompletedEpochDay = CursorUtil.getColumnIndexOrThrow(_cursor, "lastCompletedEpochDay");
          final RoutineTaskEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpNote;
            _tmpNote = _cursor.getString(_cursorIndexOfNote);
            final int _tmpHour;
            _tmpHour = _cursor.getInt(_cursorIndexOfHour);
            final int _tmpMinute;
            _tmpMinute = _cursor.getInt(_cursorIndexOfMinute);
            final int _tmpDaysOfWeekMask;
            _tmpDaysOfWeekMask = _cursor.getInt(_cursorIndexOfDaysOfWeekMask);
            final boolean _tmpNotifyWithBot;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfNotifyWithBot);
            _tmpNotifyWithBot = _tmp != 0;
            final boolean _tmpIsEnabled;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsEnabled);
            _tmpIsEnabled = _tmp_1 != 0;
            final boolean _tmpIsCompletedToday;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsCompletedToday);
            _tmpIsCompletedToday = _tmp_2 != 0;
            final long _tmpLastCompletedEpochDay;
            _tmpLastCompletedEpochDay = _cursor.getLong(_cursorIndexOfLastCompletedEpochDay);
            _result = new RoutineTaskEntity(_tmpId,_tmpTitle,_tmpNote,_tmpHour,_tmpMinute,_tmpDaysOfWeekMask,_tmpNotifyWithBot,_tmpIsEnabled,_tmpIsCompletedToday,_tmpLastCompletedEpochDay);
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
