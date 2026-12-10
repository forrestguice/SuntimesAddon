/**
    Copyright (C) 2025 Forrest Guice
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
package com.forrestguice.suntimes.crashreport;

import android.os.Build;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class ExceptionActivity0 extends androidx.appcompat.app.AppCompatActivity
{
    protected void initEdgeToEdge() {
        if (Build.VERSION.SDK_INT >= 29) {
            WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        }
    }

    protected void applyEdgeToEdgeInsets(int viewResID)
    {
        if (Build.VERSION.SDK_INT >= 29)
        {
            View layout = ((viewResID != 0) ? findViewById(viewResID) : null);
            if (layout != null)
            {
                ViewCompat.setOnApplyWindowInsetsListener(layout, new OnApplyWindowInsetsListener()
                {
                    @NonNull
                    @Override
                    public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat windowInsets)
                    {
                        Insets i = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
                        layout.setPadding(0, i.top, 0, i.bottom);
                        return WindowInsetsCompat.CONSUMED;
                    }
                });
            }
        }
    }
}
