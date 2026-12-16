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
public final class PhotoProofDao_Impl implements PhotoProofDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PhotoProofEntity> __insertionAdapterOfPhotoProofEntity;

  private final EntityDeletionOrUpdateAdapter<PhotoProofEntity> __deletionAdapterOfPhotoProofEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public PhotoProofDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPhotoProofEntity = new EntityInsertionAdapter<PhotoProofEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `photo_proofs` (`id`,`questId`,`questTitle`,`filePath`,`caption`,`capturedAtMillis`) VALUES (nullif(?, 0),?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PhotoProofEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getQuestId());
        statement.bindString(3, entity.getQuestTitle());
        statement.bindString(4, entity.getFilePath());
        statement.bindString(5, entity.getCaption());
        statement.bindLong(6, entity.getCapturedAtMillis());
      }
    };
    this.__deletionAdapterOfPhotoProofEntity = new EntityDeletionOrUpdateAdapter<PhotoProofEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `photo_proofs` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PhotoProofEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM photo_proofs";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final PhotoProofEntity photo, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfPhotoProofEntity.insertAndReturnId(photo);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final PhotoProofEntity photo, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfPhotoProofEntity.handle(photo);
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
  public Flow<List<PhotoProofEntity>> observeAllPhotos() {
    final String _sql = "SELECT * FROM photo_proofs ORDER BY capturedAtMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"photo_proofs"}, new Callable<List<PhotoProofEntity>>() {
      @Override
      @NonNull
      public List<PhotoProofEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuestId = CursorUtil.getColumnIndexOrThrow(_cursor, "questId");
          final int _cursorIndexOfQuestTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "questTitle");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "filePath");
          final int _cursorIndexOfCaption = CursorUtil.getColumnIndexOrThrow(_cursor, "caption");
          final int _cursorIndexOfCapturedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "capturedAtMillis");
          final List<PhotoProofEntity> _result = new ArrayList<PhotoProofEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PhotoProofEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpQuestId;
            _tmpQuestId = _cursor.getLong(_cursorIndexOfQuestId);
            final String _tmpQuestTitle;
            _tmpQuestTitle = _cursor.getString(_cursorIndexOfQuestTitle);
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final String _tmpCaption;
            _tmpCaption = _cursor.getString(_cursorIndexOfCaption);
            final long _tmpCapturedAtMillis;
            _tmpCapturedAtMillis = _cursor.getLong(_cursorIndexOfCapturedAtMillis);
            _item = new PhotoProofEntity(_tmpId,_tmpQuestId,_tmpQuestTitle,_tmpFilePath,_tmpCaption,_tmpCapturedAtMillis);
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
  public Object getAllOnce(final Continuation<? super List<PhotoProofEntity>> $completion) {
    final String _sql = "SELECT * FROM photo_proofs ORDER BY capturedAtMillis DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PhotoProofEntity>>() {
      @Override
      @NonNull
      public List<PhotoProofEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfQuestId = CursorUtil.getColumnIndexOrThrow(_cursor, "questId");
          final int _cursorIndexOfQuestTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "questTitle");
          final int _cursorIndexOfFilePath = CursorUtil.getColumnIndexOrThrow(_cursor, "filePath");
          final int _cursorIndexOfCaption = CursorUtil.getColumnIndexOrThrow(_cursor, "caption");
          final int _cursorIndexOfCapturedAtMillis = CursorUtil.getColumnIndexOrThrow(_cursor, "capturedAtMillis");
          final List<PhotoProofEntity> _result = new ArrayList<PhotoProofEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PhotoProofEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpQuestId;
            _tmpQuestId = _cursor.getLong(_cursorIndexOfQuestId);
            final String _tmpQuestTitle;
            _tmpQuestTitle = _cursor.getString(_cursorIndexOfQuestTitle);
            final String _tmpFilePath;
            _tmpFilePath = _cursor.getString(_cursorIndexOfFilePath);
            final String _tmpCaption;
            _tmpCaption = _cursor.getString(_cursorIndexOfCaption);
            final long _tmpCapturedAtMillis;
            _tmpCapturedAtMillis = _cursor.getLong(_cursorIndexOfCapturedAtMillis);
            _item = new PhotoProofEntity(_tmpId,_tmpQuestId,_tmpQuestTitle,_tmpFilePath,_tmpCaption,_tmpCapturedAtMillis);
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
