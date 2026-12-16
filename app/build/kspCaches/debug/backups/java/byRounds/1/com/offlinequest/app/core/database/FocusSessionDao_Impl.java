package com.offlinequest.app.core.database;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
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
public final class FocusSessionDao_Impl implements FocusSessionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<FocusSessionEntity> __insertionAdapterOfFocusSessionEntity;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<FocusSessionEntity> __updateAdapterOfFocusSessionEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public FocusSessionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfFocusSessionEntity = new EntityInsertionAdapter<FocusSessionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `focus_sessions` (`id`,`activity`,`durationMinutes`,`restrictionProfile`,`restrictedPackagesCsv`,`startedAtMillis`,`endedAtMillis`,`completed`,`xpEarned`,`coinsEarned`,`moodTag`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FocusSessionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getActivity());
        statement.bindLong(3, entity.getDurationMinutes());
        final String _tmp = __converters.fromRestrictionProfile(entity.getRestrictionProfile());
        statement.bindString(4, _tmp);
        statement.bindString(5, entity.getRestrictedPackagesCsv());
        statement.bindLong(6, entity.getStartedAtMillis());
        statement.bindLong(7, entity.getEndedAtMillis());
        final int _tmp_1 = entity.getCompleted() ? 1 : 0;
        statement.bindLong(8, _tmp_1);
        statement.bindLong(9, entity.getXpEarned());
        statement.bindLong(10, entity.getCoinsEarned());
        if (entity.getMoodTag() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getMoodTag());
        }
      }
    };
    this.__updateAdapterOfFocusSessionEntity = new EntityDeletionOrUpdateAdapter<FocusSessionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `focus_sessions` SET `id` = ?,`activity` = ?,`durationMinutes` = ?,`restrictionProfile` = ?,`restrictedPackagesCsv` = ?,`startedAtMillis` = ?,`endedAtMillis` = ?,`completed` = ?,`xpEarned` = ?,`coinsEarned` = ?,`moodTag` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FocusSessionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getActivity());
        statement.bindLong(3, entity.getDurationMinutes());
        final String _tmp = __converters.fromRestrictionProfile(entity.getRestrictionProfile());
        statement.bindString(4, _tmp);
        statement.bindString(5, entity.getRestrictedPackagesCsv());
        statement.bindLong(6, entity.getStartedAtMillis());
        statement.bindLong(7, entity.getEndedAtMillis());
        final int _tmp_1 = entity.getCompleted() ? 1 : 0;
        statement.bindLong(8, _tmp_1);
        statement.bindLong(9, entity.getXpEarned());
        statement.bindLong(10, entity.getCoinsEarned());
        if (entity.getMoodTag() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getMoodTag());
        }
        statement.bindLong(12, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM focus_sessions";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final FocusSessionEntity session,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfFocusSessionEntity.insertAndReturnId(session);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final FocusSessionEntity session,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfFocusSessionEntity.handle(session);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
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
  public Flow<List<FocusSessionEntity>> observeAllSessions() {
    final String _sql = "SELECT * FROM focus_sessions ORDER BY startedAtMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"focus_sessions"}, new Callable<List<FocusSessionEntity>>() {
      @Override
      @NonNull
      public List<FocusSessionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfActivity = CursorUtil.getColumnIndexOrThrow(_cursor, "activity");
          final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
          final int _cursorIndexOfRestrictionProfile = CursorUtil.getColumnIndexOrThrow(_cursor, "restrictionProfile");
          final int _cursorIndexOfRestrictedPackagesCsv = CursorUtil.getColumnIndexOrThrow(_cursor, "restrictedPackagesCsv");
          final int _cursorIndexOfStartedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAtMillis");
          final int _cursorIndexOfEndedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAtMillis");
          final int _cursorIndexOfCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "completed");
          final int _cursorIndexOfXpEarned = CursorUtil.getColumnIndexOrThrow(_cursor, "xpEarned");
          final int _cursorIndexOfCoinsEarned = CursorUtil.getColumnIndexOrThrow(_cursor, "coinsEarned");
          final int _cursorIndexOfMoodTag = CursorUtil.getColumnIndexOrThrow(_cursor, "moodTag");
          final List<FocusSessionEntity> _result = new ArrayList<FocusSessionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FocusSessionEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpActivity;
            _tmpActivity = _cursor.getString(_cursorIndexOfActivity);
            final int _tmpDurationMinutes;
            _tmpDurationMinutes = _cursor.getInt(_cursorIndexOfDurationMinutes);
            final RestrictionProfile _tmpRestrictionProfile;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfRestrictionProfile);
            _tmpRestrictionProfile = __converters.toRestrictionProfile(_tmp);
            final String _tmpRestrictedPackagesCsv;
            _tmpRestrictedPackagesCsv = _cursor.getString(_cursorIndexOfRestrictedPackagesCsv);
            final long _tmpStartedAtMillis;
            _tmpStartedAtMillis = _cursor.getLong(_cursorIndexOfStartedAtMillis);
            final long _tmpEndedAtMillis;
            _tmpEndedAtMillis = _cursor.getLong(_cursorIndexOfEndedAtMillis);
            final boolean _tmpCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfCompleted);
            _tmpCompleted = _tmp_1 != 0;
            final int _tmpXpEarned;
            _tmpXpEarned = _cursor.getInt(_cursorIndexOfXpEarned);
            final int _tmpCoinsEarned;
            _tmpCoinsEarned = _cursor.getInt(_cursorIndexOfCoinsEarned);
            final String _tmpMoodTag;
            if (_cursor.isNull(_cursorIndexOfMoodTag)) {
              _tmpMoodTag = null;
            } else {
              _tmpMoodTag = _cursor.getString(_cursorIndexOfMoodTag);
            }
            _item = new FocusSessionEntity(_tmpId,_tmpActivity,_tmpDurationMinutes,_tmpRestrictionProfile,_tmpRestrictedPackagesCsv,_tmpStartedAtMillis,_tmpEndedAtMillis,_tmpCompleted,_tmpXpEarned,_tmpCoinsEarned,_tmpMoodTag);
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
  public Object getAllOnce(final Continuation<? super List<FocusSessionEntity>> $completion) {
    final String _sql = "SELECT * FROM focus_sessions ORDER BY startedAtMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<FocusSessionEntity>>() {
      @Override
      @NonNull
      public List<FocusSessionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfActivity = CursorUtil.getColumnIndexOrThrow(_cursor, "activity");
          final int _cursorIndexOfDurationMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMinutes");
          final int _cursorIndexOfRestrictionProfile = CursorUtil.getColumnIndexOrThrow(_cursor, "restrictionProfile");
          final int _cursorIndexOfRestrictedPackagesCsv = CursorUtil.getColumnIndexOrThrow(_cursor, "restrictedPackagesCsv");
          final int _cursorIndexOfStartedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "startedAtMillis");
          final int _cursorIndexOfEndedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "endedAtMillis");
          final int _cursorIndexOfCompleted = CursorUtil.getColumnIndexOrThrow(_cursor, "completed");
          final int _cursorIndexOfXpEarned = CursorUtil.getColumnIndexOrThrow(_cursor, "xpEarned");
          final int _cursorIndexOfCoinsEarned = CursorUtil.getColumnIndexOrThrow(_cursor, "coinsEarned");
          final int _cursorIndexOfMoodTag = CursorUtil.getColumnIndexOrThrow(_cursor, "moodTag");
          final List<FocusSessionEntity> _result = new ArrayList<FocusSessionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FocusSessionEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpActivity;
            _tmpActivity = _cursor.getString(_cursorIndexOfActivity);
            final int _tmpDurationMinutes;
            _tmpDurationMinutes = _cursor.getInt(_cursorIndexOfDurationMinutes);
            final RestrictionProfile _tmpRestrictionProfile;
            final String _tmp;
            _tmp = _cursor.getString(_cursorIndexOfRestrictionProfile);
            _tmpRestrictionProfile = __converters.toRestrictionProfile(_tmp);
            final String _tmpRestrictedPackagesCsv;
            _tmpRestrictedPackagesCsv = _cursor.getString(_cursorIndexOfRestrictedPackagesCsv);
            final long _tmpStartedAtMillis;
            _tmpStartedAtMillis = _cursor.getLong(_cursorIndexOfStartedAtMillis);
            final long _tmpEndedAtMillis;
            _tmpEndedAtMillis = _cursor.getLong(_cursorIndexOfEndedAtMillis);
            final boolean _tmpCompleted;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfCompleted);
            _tmpCompleted = _tmp_1 != 0;
            final int _tmpXpEarned;
            _tmpXpEarned = _cursor.getInt(_cursorIndexOfXpEarned);
            final int _tmpCoinsEarned;
            _tmpCoinsEarned = _cursor.getInt(_cursorIndexOfCoinsEarned);
            final String _tmpMoodTag;
            if (_cursor.isNull(_cursorIndexOfMoodTag)) {
              _tmpMoodTag = null;
            } else {
              _tmpMoodTag = _cursor.getString(_cursorIndexOfMoodTag);
            }
            _item = new FocusSessionEntity(_tmpId,_tmpActivity,_tmpDurationMinutes,_tmpRestrictionProfile,_tmpRestrictedPackagesCsv,_tmpStartedAtMillis,_tmpEndedAtMillis,_tmpCompleted,_tmpXpEarned,_tmpCoinsEarned,_tmpMoodTag);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
