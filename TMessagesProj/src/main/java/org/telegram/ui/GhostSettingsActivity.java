package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.view.View;

import org.telegram.messenger.GhostConfig;
import org.telegram.messenger.R;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

/** [GHOST] Fork settings page: read receipts, typing and online status. */
public class GhostSettingsActivity extends UniversalFragment {

    private static final int ID_READ = 1, ID_READ_CONTENTS = 2, ID_TYPING = 3, ID_ONLINE = 4;

    @Override
    public boolean onFragmentCreate() {
        GhostConfig.load();
        return super.onFragmentCreate();
    }

    @Override
    protected CharSequence getTitle() {
        return getString(R.string.GhostSettings);
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader(getString(R.string.GhostSettingsHeader)));
        items.add(UItem.asCheck(ID_READ, getString(R.string.GhostHideRead)).setChecked(GhostConfig.hideRead));
        items.add(UItem.asShadow(-1, getString(R.string.GhostHideReadInfo)));
        items.add(UItem.asCheck(ID_READ_CONTENTS, getString(R.string.GhostHideReadContents)).setChecked(GhostConfig.hideReadContents));
        items.add(UItem.asShadow(-2, getString(R.string.GhostHideReadContentsInfo)));
        items.add(UItem.asCheck(ID_TYPING, getString(R.string.GhostHideTyping)).setChecked(GhostConfig.hideTyping));
        items.add(UItem.asCheck(ID_ONLINE, getString(R.string.GhostHideOnline)).setChecked(GhostConfig.hideOnline));
        items.add(UItem.asShadow(-3, getString(R.string.GhostHideOnlineInfo)));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        switch (item.id) {
            case ID_READ:
                GhostConfig.hideRead = !GhostConfig.hideRead;
                break;
            case ID_READ_CONTENTS:
                GhostConfig.hideReadContents = !GhostConfig.hideReadContents;
                break;
            case ID_TYPING:
                GhostConfig.hideTyping = !GhostConfig.hideTyping;
                break;
            case ID_ONLINE:
                GhostConfig.hideOnline = !GhostConfig.hideOnline;
                break;
            default:
                return;
        }
        GhostConfig.save();
        listView.adapter.update(true);
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }
}
