using System.IO;
using System.Windows;
using System.Windows.Input;
using Microsoft.Web.WebView2.Core;
using Microsoft.Web.WebView2.Wpf;

namespace KmtBrowser;
public partial class MainWindow : Window
{
    private WebView2? browser;
    private bool ready, closed, initializing, failed, loading;
    public MainWindow() { InitializeComponent(); SyncControls(); }
    private async void WindowLoaded(object sender, RoutedEventArgs e) => await InitializeBrowser();
    private async Task InitializeBrowser()
    {
        if (closed || initializing) return;
        initializing = true;
        ready = false;
        SyncControls();
        try
        {
            browser?.Dispose();
            browser = new WebView2();
            BrowserHost.Content = browser;
            var profile = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData), "KmtBrowser", "WebView2");
            var environment = await CoreWebView2Environment.CreateAsync(null, profile);
            if (closed) return;
            await browser.EnsureCoreWebView2Async(environment);
            if (closed) return;
            var core = browser.CoreWebView2;
            core.SetVirtualHostNameToFolderMapping("kmt-home.invalid", Path.Combine(AppContext.BaseDirectory, "Assets"), CoreWebView2HostResourceAccessKind.DenyCors);
            core.Settings.IsStatusBarEnabled = false;
            core.Settings.IsWebMessageEnabled = false;
            core.NavigationStarting += (_, args) =>
            {
                if (!Navigation.IsWebUrl(args.Uri)) { args.Cancel = true; ShowStatus("此連結類型暫不支援。"); return; }
                StatusPanel.Visibility = Visibility.Collapsed;
                loading = true;
                Progress.IsIndeterminate = true;
                Progress.Visibility = Visibility.Visible;
            };
            core.NavigationCompleted += (_, args) =>
            {
                loading = false;
                Progress.IsIndeterminate = false;
                Progress.Visibility = Visibility.Hidden;
                if (!args.IsSuccess && args.WebErrorStatus != CoreWebView2WebErrorStatus.OperationCanceled)
                    ShowStatus("無法載入網頁，請檢查連線，再按重新載入。");
                SyncControls();
            };
            core.SourceChanged += (_, _) => SyncControls();
            core.HistoryChanged += (_, _) => SyncControls();
            core.DocumentTitleChanged += (_, _) => Title = core.DocumentTitle + " — 國民瀏覽器";
            core.NewWindowRequested += (_, args) =>
            {
                args.Handled = true;
                if (Navigation.IsWebUrl(args.Uri)) core.Navigate(args.Uri);
                else ShowStatus("此連結類型暫不支援。");
            };
            core.ProcessFailed += (_, _) =>
            {
                failed = true;
                ready = false;
                loading = false;
                Progress.IsIndeterminate = false;
                Progress.Visibility = Visibility.Hidden;
                ShowStatus("網頁程序已停止，請按重新載入以復原。");
                SyncControls();
            };
            ready = true;
            failed = false;
            core.Navigate(Navigation.Home);
            SyncControls();
        }
        catch (Exception error)
        {
            failed = true;
            ShowStatus("無法啟動 WebView2。請確認已安裝 Microsoft Edge WebView2 Runtime，再按重新載入。 " + error.Message);
        }
        finally { initializing = false; SyncControls(); }
    }
    private void ShowStatus(string text) { Status.Text = text; StatusPanel.Visibility = Visibility.Visible; }
    private void SyncControls()
    {
        BackButton.IsEnabled = ready && browser?.CanGoBack == true;
        ForwardButton.IsEnabled = ready && browser?.CanGoForward == true;
        ReloadButton.IsEnabled = !initializing;
        if (ready && !Address.IsKeyboardFocusWithin)
            Address.Text = browser?.Source?.AbsoluteUri == Navigation.Home ? "" : browser?.Source?.AbsoluteUri ?? "";
    }
    private void GoBack(object sender, RoutedEventArgs e) { if (ready && browser!.CanGoBack) browser.GoBack(); }
    private void GoForward(object sender, RoutedEventArgs e) { if (ready && browser!.CanGoForward) browser.GoForward(); }
    private void GoHome(object sender, RoutedEventArgs e) { if (ready) browser!.CoreWebView2.Navigate(Navigation.Home); }
    private async void Reload(object sender, RoutedEventArgs e)
    {
        if (failed || !ready) await InitializeBrowser();
        else browser!.Reload();
    }
    private void AddressFocused(object sender, KeyboardFocusChangedEventArgs e) => Address.SelectAll();
    private void AddressKeyDown(object sender, KeyEventArgs e)
    {
        if (e.Key != Key.Enter || !ready) return;
        var target = Navigation.Resolve(Address.Text);
        if (target == null) { ShowStatus("請輸入有效的 HTTP 或 HTTPS 網址。"); return; }
        browser!.Focus();
        browser.CoreWebView2.Navigate(target);
        e.Handled = true;
    }
    private void WindowKeyDown(object sender, KeyEventArgs e)
    {
        var key = e.Key == Key.System ? e.SystemKey : e.Key;
        if (Keyboard.Modifiers == ModifierKeys.Control && key == Key.L) { Address.Focus(); Address.SelectAll(); }
        else if ((Keyboard.Modifiers == ModifierKeys.Control && key == Key.R) || key == Key.F5) Reload(this, new RoutedEventArgs());
        else if (Keyboard.Modifiers == ModifierKeys.Alt && key == Key.Left) GoBack(this, new RoutedEventArgs());
        else if (Keyboard.Modifiers == ModifierKeys.Alt && key == Key.Right) GoForward(this, new RoutedEventArgs());
        else if (Keyboard.Modifiers == ModifierKeys.Alt && key == Key.Home) GoHome(this, new RoutedEventArgs());
        else if (key == Key.Escape && ready && loading) browser!.CoreWebView2.Stop();
        else return;
        e.Handled = true;
    }
    private async void WindowStateChanged(object? sender, EventArgs e)
    {
        if (!ready || browser == null) return;
        var view = browser;
        try
        {
            if (WindowState == WindowState.Minimized)
            {
                view.Visibility = Visibility.Hidden;
                await view.CoreWebView2.TrySuspendAsync();
                // A restore can race the asynchronous suspension.
                if (!closed && ready && ReferenceEquals(view, browser) && WindowState != WindowState.Minimized)
                { view.CoreWebView2.Resume(); view.Visibility = Visibility.Visible; }
            }
            else { view.CoreWebView2.Resume(); view.Visibility = Visibility.Visible; }
        }
        catch (Exception) when (closed || !ready || !ReferenceEquals(view, browser)) { }
        catch (InvalidOperationException) { /* A navigating page may decline suspension. */ }
    }
    private void WindowClosed(object? sender, EventArgs e) { closed = true; ready = false; browser?.Dispose(); }
}
