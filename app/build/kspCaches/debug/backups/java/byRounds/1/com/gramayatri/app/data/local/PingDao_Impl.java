package com.gramayatri.app.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.gramayatri.app.data.local.entities.PingEntity;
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
public final class PingDao_Impl implements PingDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<PingEntity> __insertionAdapterOfPingEntity;

  private final SharedSQLiteStatement __preparedStmtOfMarkSynced;

  public PingDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPingEntity = new EntityInsertionAdapter<PingEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `pings` (`pingId`,`routeId`,`userId`,`stopId`,`timestamp`,`reporterName`,`pingType`,`isSynced`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final PingEntity entity) {
        statement.bindString(1, entity.getPingId());
        statement.bindString(2, entity.getRouteId());
        statement.bindString(3, entity.getUserId());
        statement.bindString(4, entity.getStopId());
        statement.bindLong(5, entity.getTimestamp());
        statement.bindString(6, entity.getReporterName());
        statement.bindString(7, entity.getPingType());
        final int _tmp = entity.isSynced() ? 1 : 0;
        statement.bindLong(8, _tmp);
      }
    };
    this.__preparedStmtOfMarkSynced = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE pings SET isSynced = 1 WHERE pingId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertPing(final PingEntity ping, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfPingEntity.insert(ping);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object markSynced(final String pingId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkSynced.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, pingId);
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
          __preparedStmtOfMarkSynced.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<PingEntity>> getPingsForRoute(final String routeId) {
    final String _sql = "SELECT * FROM pings WHERE routeId = ? ORDER BY timestamp DESC LIMIT 20";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, routeId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"pings"}, new Callable<List<PingEntity>>() {
      @Override
      @NonNull
      public List<PingEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPingId = CursorUtil.getColumnIndexOrThrow(_cursor, "pingId");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfStopId = CursorUtil.getColumnIndexOrThrow(_cursor, "stopId");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfReporterName = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterName");
          final int _cursorIndexOfPingType = CursorUtil.getColumnIndexOrThrow(_cursor, "pingType");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final List<PingEntity> _result = new ArrayList<PingEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PingEntity _item;
            final String _tmpPingId;
            _tmpPingId = _cursor.getString(_cursorIndexOfPingId);
            final String _tmpRouteId;
            _tmpRouteId = _cursor.getString(_cursorIndexOfRouteId);
            final String _tmpUserId;
            _tmpUserId = _cursor.getString(_cursorIndexOfUserId);
            final String _tmpStopId;
            _tmpStopId = _cursor.getString(_cursorIndexOfStopId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpReporterName;
            _tmpReporterName = _cursor.getString(_cursorIndexOfReporterName);
            final String _tmpPingType;
            _tmpPingType = _cursor.getString(_cursorIndexOfPingType);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            _item = new PingEntity(_tmpPingId,_tmpRouteId,_tmpUserId,_tmpStopId,_tmpTimestamp,_tmpReporterName,_tmpPingType,_tmpIsSynced);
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
  public Object getUnsyncedPings(final Continuation<? super List<PingEntity>> $completion) {
    final String _sql = "SELECT * FROM pings WHERE isSynced = 0";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<PingEntity>>() {
      @Override
      @NonNull
      public List<PingEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPingId = CursorUtil.getColumnIndexOrThrow(_cursor, "pingId");
          final int _cursorIndexOfRouteId = CursorUtil.getColumnIndexOrThrow(_cursor, "routeId");
          final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "userId");
          final int _cursorIndexOfStopId = CursorUtil.getColumnIndexOrThrow(_cursor, "stopId");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfReporterName = CursorUtil.getColumnIndexOrThrow(_cursor, "reporterName");
          final int _cursorIndexOfPingType = CursorUtil.getColumnIndexOrThrow(_cursor, "pingType");
          final int _cursorIndexOfIsSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "isSynced");
          final List<PingEntity> _result = new ArrayList<PingEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final PingEntity _item;
            final String _tmpPingId;
            _tmpPingId = _cursor.getString(_cursorIndexOfPingId);
            final String _tmpRouteId;
            _tmpRouteId = _cursor.getString(_cursorIndexOfRouteId);
            final String _tmpUserId;
            _tmpUserId = _cursor.getString(_cursorIndexOfUserId);
            final String _tmpStopId;
            _tmpStopId = _cursor.getString(_cursorIndexOfStopId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpReporterName;
            _tmpReporterName = _cursor.getString(_cursorIndexOfReporterName);
            final String _tmpPingType;
            _tmpPingType = _cursor.getString(_cursorIndexOfPingType);
            final boolean _tmpIsSynced;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsSynced);
            _tmpIsSynced = _tmp != 0;
            _item = new PingEntity(_tmpPingId,_tmpRouteId,_tmpUserId,_tmpStopId,_tmpTimestamp,_tmpReporterName,_tmpPingType,_tmpIsSynced);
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
