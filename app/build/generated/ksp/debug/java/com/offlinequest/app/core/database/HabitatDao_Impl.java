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
public final class HabitatDao_Impl implements HabitatDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<HabitatItemEntity> __insertionAdapterOfHabitatItemEntity;

  private final EntityDeletionOrUpdateAdapter<HabitatItemEntity> __updateAdapterOfHabitatItemEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public HabitatDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfHabitatItemEntity = new EntityInsertionAdapter<HabitatItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `habitat_items` (`id`,`name`,`category`,`priceCoins`,`isOwned`,`isPlaced`,`iconKey`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HabitatItemEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCategory());
        statement.bindLong(4, entity.getPriceCoins());
        final int _tmp = entity.isOwned() ? 1 : 0;
        statement.bindLong(5, _tmp);
        final int _tmp_1 = entity.isPlaced() ? 1 : 0;
        statement.bindLong(6, _tmp_1);
        statement.bindString(7, entity.getIconKey());
      }
    };
    this.__updateAdapterOfHabitatItemEntity = new EntityDeletionOrUpdateAdapter<HabitatItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `habitat_items` SET `id` = ?,`name` = ?,`category` = ?,`priceCoins` = ?,`isOwned` = ?,`isPlaced` = ?,`iconKey` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final HabitatItemEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getName());
        statement.bindString(3, entity.getCategory());
        statement.bindLong(4, entity.getPriceCoins());
        final int _tmp = entity.isOwned() ? 1 : 0;
        statement.bindLong(5, _tmp);
        final int _tmp_1 = entity.isPlaced() ? 1 : 0;
        statement.bindLong(6, _tmp_1);
        statement.bindString(7, entity.getIconKey());
        statement.bindString(8, entity.getId());
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM habitat_items";
        return _query;
      }
    };
  }

  @Override
  public Object insertAll(final List<HabitatItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfHabitatItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final HabitatItemEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfHabitatItemEntity.handle(item);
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
  public Flow<List<HabitatItemEntity>> observeAllItems() {
    final String _sql = "SELECT * FROM habitat_items ORDER BY priceCoins ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"habitat_items"}, new Callable<List<HabitatItemEntity>>() {
      @Override
      @NonNull
      public List<HabitatItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfPriceCoins = CursorUtil.getColumnIndexOrThrow(_cursor, "priceCoins");
          final int _cursorIndexOfIsOwned = CursorUtil.getColumnIndexOrThrow(_cursor, "isOwned");
          final int _cursorIndexOfIsPlaced = CursorUtil.getColumnIndexOrThrow(_cursor, "isPlaced");
          final int _cursorIndexOfIconKey = CursorUtil.getColumnIndexOrThrow(_cursor, "iconKey");
          final List<HabitatItemEntity> _result = new ArrayList<HabitatItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HabitatItemEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final int _tmpPriceCoins;
            _tmpPriceCoins = _cursor.getInt(_cursorIndexOfPriceCoins);
            final boolean _tmpIsOwned;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsOwned);
            _tmpIsOwned = _tmp != 0;
            final boolean _tmpIsPlaced;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsPlaced);
            _tmpIsPlaced = _tmp_1 != 0;
            final String _tmpIconKey;
            _tmpIconKey = _cursor.getString(_cursorIndexOfIconKey);
            _item = new HabitatItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpPriceCoins,_tmpIsOwned,_tmpIsPlaced,_tmpIconKey);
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
  public Object getAllOnce(final Continuation<? super List<HabitatItemEntity>> $completion) {
    final String _sql = "SELECT * FROM habitat_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<HabitatItemEntity>>() {
      @Override
      @NonNull
      public List<HabitatItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfPriceCoins = CursorUtil.getColumnIndexOrThrow(_cursor, "priceCoins");
          final int _cursorIndexOfIsOwned = CursorUtil.getColumnIndexOrThrow(_cursor, "isOwned");
          final int _cursorIndexOfIsPlaced = CursorUtil.getColumnIndexOrThrow(_cursor, "isPlaced");
          final int _cursorIndexOfIconKey = CursorUtil.getColumnIndexOrThrow(_cursor, "iconKey");
          final List<HabitatItemEntity> _result = new ArrayList<HabitatItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final HabitatItemEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpName;
            _tmpName = _cursor.getString(_cursorIndexOfName);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final int _tmpPriceCoins;
            _tmpPriceCoins = _cursor.getInt(_cursorIndexOfPriceCoins);
            final boolean _tmpIsOwned;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsOwned);
            _tmpIsOwned = _tmp != 0;
            final boolean _tmpIsPlaced;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsPlaced);
            _tmpIsPlaced = _tmp_1 != 0;
            final String _tmpIconKey;
            _tmpIconKey = _cursor.getString(_cursorIndexOfIconKey);
            _item = new HabitatItemEntity(_tmpId,_tmpName,_tmpCategory,_tmpPriceCoins,_tmpIsOwned,_tmpIsPlaced,_tmpIconKey);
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
