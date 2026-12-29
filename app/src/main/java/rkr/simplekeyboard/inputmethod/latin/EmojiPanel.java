/*
 * Copyright 2026 Raimondas Rimkus
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package rkr.simplekeyboard.inputmethod.latin;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;

import rkr.simplekeyboard.inputmethod.R;

/**
 * Panel that replaces the keyboard while the user picks an emoji.
 * Emoji glyphs unavailable in the system fonts are filtered out on first open.
 */
public final class EmojiPanel extends LinearLayout
        implements AdapterView.OnItemClickListener, View.OnClickListener {
    public interface Listener {
        void onEmojiSelected(String emoji);
        void onDeleteKey();
        void onBackKey();
    }

    private static final int VARIATION_SELECTOR_16 = 0xFE0F;

    private final ArrayList<String> mEmojiList = new ArrayList<>();
    private final EmojiAdapter mAdapter = new EmojiAdapter();
    private final int mTextColor;
    private final int mCellHeight;
    private GridView mGridView;
    private Listener mListener;
    private boolean mEmojiLoaded;

    public EmojiPanel(final Context context, final AttributeSet attrs) {
        super(context, attrs);
        final TypedArray textColor = context.obtainStyledAttributes(
                new int[] {R.attr.functionalTextColor});
        try {
            mTextColor = textColor.getColor(0, Color.BLACK);
        } finally {
            textColor.recycle();
        }
        mCellHeight = (int) (52 * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onFinishInflate() {
        super.onFinishInflate();
        mGridView = findViewById(R.id.emoji_grid);
        mGridView.setAdapter(mAdapter);
        mGridView.setOnItemClickListener(this);
        findViewById(R.id.emoji_back_key).setOnClickListener(this);
        findViewById(R.id.emoji_delete_key).setOnClickListener(this);
    }

    public void setListener(final Listener listener) {
        mListener = listener;
    }

    public void open(final int height) {
        loadEmoji();
        final ViewGroup.LayoutParams layoutParams = getLayoutParams();
        if (layoutParams != null && height > 0 && layoutParams.height != height) {
            layoutParams.height = height;
            setLayoutParams(layoutParams);
        }
        if (getVisibility() != VISIBLE) {
            setVisibility(VISIBLE);
        }
    }

    public void close() {
        setVisibility(GONE);
    }

    public boolean isOpen() {
        return getVisibility() == VISIBLE;
    }

    private void loadEmoji() {
        if (mEmojiLoaded) {
            return;
        }
        mEmojiLoaded = true;
        final Paint glyphChecker = new Paint();
        final StringBuilder emoji = new StringBuilder();
        final StringBuilder glyphProbe = new StringBuilder();
        for (final int[] sequence : EmojiList.SEQUENCES) {
            emoji.setLength(0);
            glyphProbe.setLength(0);
            for (final int codePoint : sequence) {
                emoji.appendCodePoint(codePoint);
                if (codePoint != VARIATION_SELECTOR_16) {
                    glyphProbe.appendCodePoint(codePoint);
                }
            }
            if (glyphProbe.length() > 0 && glyphChecker.hasGlyph(glyphProbe.toString())) {
                mEmojiList.add(emoji.toString());
            }
        }
        mAdapter.notifyDataSetChanged();
    }

    @Override
    public void onItemClick(final AdapterView<?> parent, final View view, final int position,
            final long id) {
        if (mListener != null) {
            mListener.onEmojiSelected(mEmojiList.get(position));
        }
    }

    @Override
    public void onClick(final View view) {
        if (mListener == null) {
            return;
        }
        final int id = view.getId();
        if (id == R.id.emoji_back_key) {
            mListener.onBackKey();
        } else if (id == R.id.emoji_delete_key) {
            mListener.onDeleteKey();
        }
    }

    private final class EmojiAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return mEmojiList.size();
        }

        @Override
        public Object getItem(final int position) {
            return mEmojiList.get(position);
        }

        @Override
        public long getItemId(final int position) {
            return position;
        }

        @Override
        public View getView(final int position, final View convertView,
                final ViewGroup parent) {
            final TextView view;
            if (convertView == null) {
                view = new TextView(getContext());
                view.setLayoutParams(new GridView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, mCellHeight));
                view.setGravity(Gravity.CENTER);
                view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 28);
                view.setTextColor(mTextColor);
                view.setIncludeFontPadding(false);
            } else {
                view = (TextView) convertView;
            }
            final String emoji = mEmojiList.get(position);
            view.setText(emoji);
            view.setContentDescription(emoji);
            return view;
        }
    }
}
