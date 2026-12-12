/*
    Copyright (C) 2020 Forrest Guice
    This file is part of SuntimesWidget.

    SuntimesWidget is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    SuntimesWidget is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with SuntimesWidget.  If not, see <http://www.gnu.org/licenses/>.
*/

package com.forrestguice.suntimes.calendar;

import android.annotation.TargetApi;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.provider.CalendarContract;
import android.util.Log;

import com.forrestguice.suntimes.annotation.NonNull;
import com.forrestguice.suntimes.annotation.Nullable;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * Addons can use this helper to implement a ContentProvider to supply calendar events to SuntimesCalendar.
 *
 * Addons should declare the availability of their provider(s) in the manifest with an intent-filter
 * and with meta-data (containing a | delimited list of provider's URI).
 *
 *     <meta-data android:name="SuntimesCalendarReference" android:value="content://calendar.provider1|content://calendar.provider2|..." />
 *     <intent-filter>
 *         <action android:name="suntimes.action.ADD_CALENDAR" />
 *         <category android:name="suntimes.SUNTIMES_CALENDAR" />
 *     </intent-filter>
 *
 */
@SuppressWarnings("WeakerAccess")
@TargetApi(14)
public class CalendarHelper
{
    public static final String CATEGORY_SUNTIMES_CALENDAR = "suntimes.SUNTIMES_CALENDAR";
    public static final String ACTION_ADD_CALENDAR = "suntimes.action.ADD_CALENDAR";

    public static final String COLUMN_CALENDAR_NAME = "calendar_name";             // String (calendar ID)
    public static final String COLUMN_CALENDAR_TITLE = "calendar_title";           // String (display string)
    public static final String COLUMN_CALENDAR_SUMMARY = "calendar_summary";       // String (display string)
    public static final String COLUMN_CALENDAR_COLOR = "calendar_color";           // int (color)

    public static final String COLUMN_CALENDAR_TEMPLATE_TITLE = "template_title";               // String (template title element)
    public static final String COLUMN_CALENDAR_TEMPLATE_DESCRIPTION = "template_description";   // String (template description element)
    public static final String COLUMN_CALENDAR_TEMPLATE_LOCATION = "template_location";         // String (template location element)
    public static final String COLUMN_CALENDAR_TEMPLATE_STRINGS = "template_strings";           // String (template strings)
    public static final String COLUMN_CALENDAR_TEMPLATE_FLAGS = "template_flags";               // bool as String (template flags)
    public static final String COLUMN_CALENDAR_TEMPLATE_FLAG_LABELS = "template_flag_labels";   // String (flag labels)
    public static final String COLUMN_CALENDAR_TEMPLATE_PATTERNS = "template_patterns";         // String (template pattern)
    public static final String COLUMN_CALENDAR_TEMPLATE_PATTERN_HELP = "template_pattern_help"; // String (pattern help)

    public static final String QUERY_CALENDAR_INFO = "calendarInfo";
    public static final String[] QUERY_CALENDAR_INFO_PROJECTION = new String[] {
            COLUMN_CALENDAR_NAME, COLUMN_CALENDAR_TITLE, COLUMN_CALENDAR_SUMMARY, COLUMN_CALENDAR_COLOR,
            COLUMN_CALENDAR_TEMPLATE_TITLE, COLUMN_CALENDAR_TEMPLATE_DESCRIPTION, COLUMN_CALENDAR_TEMPLATE_LOCATION
    };

    public static final String QUERY_CALENDAR_TEMPLATE_STRINGS = "calendarTemplateStrings";
    public static final String[] QUERY_CALENDAR_TEMPLATE_STRINGS_PROJECTION = new String[] { COLUMN_CALENDAR_TEMPLATE_STRINGS };

    public static final String QUERY_CALENDAR_TEMPLATE_FLAGS = "calendarTemplateFlags";
    public static final String[] QUERY_CALENDAR_TEMPLATE_FLAGS_PROJECTION = new String[] { COLUMN_CALENDAR_TEMPLATE_FLAGS, COLUMN_CALENDAR_TEMPLATE_FLAG_LABELS };

    public static final String QUERY_CALENDAR_TEMPLATE_PATTERNS = "calendarTemplatePatterns";
    public static final String[] QUERY_CALENDAR_TEMPLATE_PATTERNS_PROJECTION = new String[] { COLUMN_CALENDAR_TEMPLATE_PATTERNS, COLUMN_CALENDAR_TEMPLATE_PATTERN_HELP };

    public static final String QUERY_CALENDAR_CONTENT = "calendarContent";
    public static final String[] QUERY_CALENDAR_CONTENT_PROJECTION = new String[] {
            CalendarContract.Events.TITLE, CalendarContract.Events.DESCRIPTION, CalendarContract.Events.EVENT_TIMEZONE,
            CalendarContract.Events.DTSTART, CalendarContract.Events.DTEND, CalendarContract.Events.EVENT_LOCATION,
            CalendarContract.Events.AVAILABILITY, CalendarContract.Events.GUESTS_CAN_INVITE_OTHERS, CalendarContract.Events.GUESTS_CAN_SEE_GUESTS, CalendarContract.Events.GUESTS_CAN_MODIFY
    };

    /**
     * Creates a ContentValues containing CalendarContract values describing some event.
     * @param title event title
     * @param description event description
     * @param location even location (label)
     * @param time either the start time or both start and end times as Calendar objects (also used to obtain event TimeZone)
     * @return a ContentValues containing the CalendarContract values describing the event
     */
    @TargetApi(14)
    public static ContentValues createEventValues(String title, String description, @Nullable String location, Calendar... time)
    {
        ContentValues v = new ContentValues();
        v.put(CalendarContract.Events.TITLE, title);
        v.put(CalendarContract.Events.DESCRIPTION, description);

        if (time.length > 0)
        {
            v.put(CalendarContract.Events.EVENT_TIMEZONE, time[0].getTimeZone().getID());
            if (time.length >= 2)
            {
                v.put(CalendarContract.Events.DTSTART, time[0].getTimeInMillis());
                v.put(CalendarContract.Events.DTEND, time[1].getTimeInMillis());
            } else {
                v.put(CalendarContract.Events.DTSTART, time[0].getTimeInMillis());
                v.put(CalendarContract.Events.DTEND, time[0].getTimeInMillis());
            }
        } else {
            Log.w(CalendarHelper.class.getSimpleName(), "createEventContentValues: missing time arg (empty array); creating event without start or end time.");
        }

        if (location != null) {
            v.put(CalendarContract.Events.EVENT_LOCATION, location);
        }

        v.put(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_FREE);
        v.put(CalendarContract.Events.GUESTS_CAN_INVITE_OTHERS, "0");
        v.put(CalendarContract.Events.GUESTS_CAN_SEE_GUESTS, "0");
        v.put(CalendarContract.Events.GUESTS_CAN_MODIFY, "0");
        return v;
    }

    /**
     * Convenience method for putting CalendarContract values into a MatrixCursor.
     * @param cursor the MatrixCursor to add values to
     * @param values a list of events; ContentValues containing CalendarContract values
     * @return a reference to the cursor passed to this method
     */
    @TargetApi(14)
    public static MatrixCursor addEventValuesToCursor(MatrixCursor cursor, ArrayList<ContentValues> values)
    {
        if (cursor == null || values == null) {
            Log.w(CalendarHelper.class.getSimpleName(), "addEventValues: null cursor of values! skipping");
            return cursor;
        }

        for (int i=0; i<values.size(); i++)
        {
            ContentValues v = values.get(i);
            cursor.addRow(new Object[] {
                    v.get(CalendarContract.Events.TITLE), v.get(CalendarContract.Events.DESCRIPTION), v.get(CalendarContract.Events.EVENT_TIMEZONE),
                    v.get(CalendarContract.Events.DTSTART), v.get(CalendarContract.Events.DTEND), v.get(CalendarContract.Events.EVENT_LOCATION),
                    v.get(CalendarContract.Events.AVAILABILITY), v.get(CalendarContract.Events.GUESTS_CAN_INVITE_OTHERS), v.get(CalendarContract.Events.GUESTS_CAN_SEE_GUESTS), v.get(CalendarContract.Events.GUESTS_CAN_MODIFY)
            });
        }
        return cursor;
    }

    /**
     * Retrieves user-defined calendar template from SuntimesCalendars (if defined).
     * @param context used by contentResolver
     * @param calendarName calendar name
     * @return String[3] {title, desc, location} (elements will be null if undefined)
     */
    public static String[] queryCalendarTemplate(@NonNull Context context, @NonNull String calendarName)
    {
        String[] elements = new String[3];
        ContentResolver resolver = context.getContentResolver();
        if (resolver != null)
        {
            Uri uri = Uri.parse("content://" + AUTHORITY + "/" + CalendarEventTemplateContract.QUERY_TEMPLATE + "/" + calendarName);
            try {
                Cursor cursor = resolver.query(uri, CalendarEventTemplateContract.QUERY_TEMPLATE_PROJECTION, null, null, null);
                if (cursor != null)
                {
                    cursor.moveToFirst();
                    if (!cursor.isAfterLast())
                    {
                        int i_template_title = cursor.getColumnIndex(CalendarEventTemplateContract.COLUMN_TEMPLATE_TITLE);
                        int i_template_desc = cursor.getColumnIndex(CalendarEventTemplateContract.COLUMN_TEMPLATE_DESCRIPTION);
                        int i_template_location = cursor.getColumnIndex(CalendarEventTemplateContract.COLUMN_TEMPLATE_LOCATION);
                        elements[0] = (i_template_title >= 0 ? cursor.getString(i_template_title) : null);
                        elements[1] = (i_template_desc >= 0 ? cursor.getString(i_template_desc) : null);
                        elements[2] = (i_template_location >= 0 ? cursor.getString(i_template_location) : null);
                    }
                    cursor.close();
                }

            } catch (SecurityException e) {
                Log.e("CalendarHelper", "queryCalendarTemplate: Unable to access " + AUTHORITY + "! " + e);
            }
        }
        return elements;
    }

    /**
     * Retrieves user-defined calendar strings from SuntimesCalendars (if defined).
     * @param context used by contentResolver
     * @param calendarName calendar name
     * @return String[] (or null if undefined)
     */
    @Nullable
    public static String[] queryCalendarTemplateStrings(@NonNull Context context, @NonNull String calendarName)
    {
        String[] strings = null;
        ContentResolver resolver = context.getContentResolver();
        if (resolver != null)
        {
            Uri uri = Uri.parse("content://" + AUTHORITY + "/" + CalendarEventTemplateContract.QUERY_STRINGS + "/" + calendarName);
            try {
                Cursor cursor = resolver.query(uri, CalendarEventTemplateContract.QUERY_STRINGS_PROJECTION, null, null, null);
                if (cursor != null)
                {
                    strings = new String[cursor.getCount()];
                    int c = 0;
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast())
                    {
                        int i_template_strings = cursor.getColumnIndex(CalendarEventTemplateContract.COLUMN_TEMPLATE_STRINGS);
                        strings[c] = (i_template_strings >= 0 ? cursor.getString(i_template_strings) : null);
                        cursor.moveToNext();
                        c++;
                    }
                    cursor.close();
                }

            } catch (SecurityException e) {
                Log.e("CalendarHelper", "queryCalendarTemplate: Unable to access " + AUTHORITY + "! " + e);
            }
        }
        return strings;
    }

    /**
     * Retrieves user-defined calendar flags from SuntimesCalendars (if defined).
     * @param context used by contentResolver
     * @param calendarName calendar name
     * @return boolean[] (or null if undefined)
     */
    @Nullable
    public static boolean[] queryCalendarTemplateFlags(@NonNull Context context, @NonNull String calendarName)
    {
        boolean[] flags = null;
        ContentResolver resolver = context.getContentResolver();
        if (resolver != null)
        {
            Uri uri = Uri.parse("content://" + AUTHORITY + "/" + CalendarEventTemplateContract.QUERY_FLAGS + "/" + calendarName);
            try {
                Cursor cursor = resolver.query(uri, CalendarEventTemplateContract.QUERY_FLAGS_PROJECTION, null, null, null);
                if (cursor != null)
                {
                    flags = new boolean[cursor.getCount()];
                    int c = 0;
                    cursor.moveToFirst();
                    while (!cursor.isAfterLast())
                    {
                        int i = cursor.getColumnIndex(CalendarEventTemplateContract.COLUMN_TEMPLATE_FLAGS);
                        flags[c] = (i >= 0 ? Boolean.parseBoolean(cursor.getString(i)) : true);
                        cursor.moveToNext();
                        c++;
                    }
                    cursor.close();
                }

            } catch (SecurityException e) {
                Log.e("CalendarHelper", "queryCalendarTemplate: Unable to access " + AUTHORITY + "! " + e);
            }
        }
        return flags;
    }

    /**
     * Creates a MatrixCursor containing template string values.
     * @param values array of template string values
     * @return a MatrixCursor of template string values
     */
    public static Cursor createTemplateStringsCursor(@Nullable String[] values) {
        return createTemplateStringsCursor(values, null);
    }
    public static Cursor createTemplateStringsCursor(@Nullable String[] values, @Nullable String[] projection)
    {
        String[] columns = (projection != null ? projection : QUERY_CALENDAR_TEMPLATE_STRINGS_PROJECTION);
        MatrixCursor cursor = new MatrixCursor(columns);
        if (values != null && values.length > 0)
        {
            for (int i=0; i<values.length; i++)
            {
                Object[] row = new Object[columns.length];
                for (int j=0; j<columns.length; j++)
                {
                    switch (columns[j])
                    {
                        case CalendarEventTemplateContract.COLUMN_TEMPLATE_STRINGS:
                            row[j] = values[i];
                            break;

                        default:
                            row[j] = null;
                            break;
                    }
                }
                cursor.addRow(row);
            }
        }
        return cursor;
    }

    /**
     * @param values array of flags
     * @param labels array of flags labels
     * @return a MatrixCursor of template flags
     */
    public static Cursor createTemplateFlagsCursor(@Nullable boolean[] values, @Nullable String[] labels) {
        return createTemplateFlagsCursor(values, labels, null);
    }
    public static Cursor createTemplateFlagsCursor(@Nullable boolean[] values, @Nullable String[] labels, @Nullable String[] projection)
    {
        String[] columns = (projection != null ? projection : QUERY_CALENDAR_TEMPLATE_FLAGS_PROJECTION);
        MatrixCursor cursor = new MatrixCursor(columns);
        if (values != null && values.length > 0)
        {
            for (int i=0; i<values.length; i++)
            {
                Object[] row = new Object[columns.length];
                for (int j=0; j<columns.length; j++)
                {
                    switch (columns[j])
                    {
                        case CalendarEventTemplateContract.COLUMN_TEMPLATE_FLAGS:
                            row[j] = Boolean.toString(values[i]);
                            break;

                        case CalendarEventTemplateContract.COLUMN_TEMPLATE_FLAG_LABELS:
                            row[j] = labels[i];
                            break;

                        default:
                            row[j] = null;
                            break;
                    }
                }
                cursor.addRow(row);
            }
        }
        return cursor;
    }

    /**
     * @param values array of patterns
     * @param help array of pattern help
     * @return a MatrixCursor of template patterns
     */
    public static Cursor createTemplatePatternsCursor(@Nullable String[] values, @Nullable String[] help) {
        return createTemplatePatternsCursor(values, help, null);
    }
    public static Cursor createTemplatePatternsCursor(@Nullable String[] values, @Nullable String[] help, @Nullable String[] projection)
    {
        String[] columns = (projection != null ? projection : QUERY_CALENDAR_TEMPLATE_PATTERNS_PROJECTION);
        MatrixCursor cursor = new MatrixCursor(columns);
        if (values != null && values.length > 0)
        {
            for (int i=0; i<values.length; i++)
            {
                Object[] row = new Object[columns.length];
                for (int j=0; j<columns.length; j++)
                {
                    switch (columns[j])
                    {
                        case CalendarHelper.COLUMN_CALENDAR_TEMPLATE_PATTERNS:
                            row[j] = values[i];
                            break;

                        case CalendarHelper.COLUMN_CALENDAR_TEMPLATE_PATTERN_HELP:
                            row[j] = help[i];
                            break;

                        default:
                            row[j] = null;
                            break;
                    }
                }
                cursor.addRow(row);
            }
        }
        return cursor;
    }

    public static String AUTHORITY = CalendarEventTemplateContract.AUTHORITY;
    public static void setAuthorityRoot(@NonNull String value) {
        AUTHORITY = value + "." + CalendarEventTemplateContract.AUTHORITY_ID;
    }

}
