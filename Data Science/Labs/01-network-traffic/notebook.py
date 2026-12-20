import marimo

__generated_with = "0.26.1"
app = marimo.App(
    width="full",
    css_file="/home/devmiho/FSCE/Data Science/gemini-code-1797787138749.css",
    auto_download=["ipynb"],
)


@app.cell
def _():
    import marimo as mo

    return (mo,)


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    # Laboratory Exercise 4: Network Traffic

    An internet provider wants to recognize the kind of traffic in a network flow from summary statistics, so that it can plan capacity without inspecting the content. Each row is one synthetic flow, and the class is the kind of traffic: browsing, video, download, or gaming. The classes are not equally common, and none of the measurements separates them on its own.

    The file `data/flows.csv` contains the following columns.

    | Column | Meaning |
    | --- | --- |
    | `flow_id` | This identifier distinguishes flows. Exclude it from the predictors. |
    | `mean_packet_bytes` | This is the mean packet size in bytes. |
    | `duration_s` | This is the duration of the flow in seconds. |
    | `packets_per_s` | This is the mean number of packets per second. A blank cell means the probe did not report it. |
    | `jitter_ms` | This is the variation in packet arrival times in milliseconds. |
    | `upload_share` | This is the share of bytes sent by the client. |
    | `dns_queries` | This is the number of name lookups during the flow. |
    | `payload_entropy` | This is the entropy of the payload bytes in bits per byte. |
    | `port_changes` | This is the number of times the flow changed its port. |
    | `protocol` | The transport protocol is TCP, QUIC, or UDP. |
    | `traffic_type` | This is the class to predict. |

    Complete Tasks 1 to 5 before the laboratory session. Keep the code and the tables or plots you use to support your answers in your notebook, since you will consult it during the quiz.

    Use seed 2026 for every random step, as the task text states. Run on the CPU with one thread, so that your results match those the quiz expects as closely as possible.
    """)


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    ## Setup
    """)


@app.cell
def _():
    import copy
    import os
    import tempfile
    from collections.abc import Callable
    from pathlib import Path

    # Limit OpenMP threads before importing packages that load their own runtime.
    os.environ.setdefault("OMP_NUM_THREADS", "1")
    import torch

    import matplotlib.pyplot as plt
    import numpy as np
    import pandas as pd
    from sklearn.compose import ColumnTransformer
    from sklearn.dummy import DummyClassifier
    from sklearn.impute import SimpleImputer
    from sklearn.linear_model import LogisticRegression
    from sklearn.metrics import ConfusionMatrixDisplay, accuracy_score, confusion_matrix, f1_score
    from sklearn.model_selection import train_test_split
    from sklearn.pipeline import make_pipeline
    from sklearn.preprocessing import LabelEncoder, OneHotEncoder, StandardScaler
    from threadpoolctl import threadpool_limits
    from torch import Tensor, nn
    from torch.optim import Optimizer
    from torch.optim.lr_scheduler import CosineAnnealingLR, LRScheduler, ReduceLROnPlateau, StepLR
    from torch.utils.data import DataLoader, Dataset

    DATA = Path("data")
    SEED = 2026
    DEVICE = torch.device("cpu")
    torch.set_num_threads(1)
    torch.use_deterministic_algorithms(True)
    flows = pd.read_csv(DATA / "flows.csv")
    flows.head()
    return (
        ColumnTransformer,
        DataLoader,
        Dataset,
        DummyClassifier,
        LogisticRegression,
        OneHotEncoder,
        SimpleImputer,
        StandardScaler,
        accuracy_score,
        copy,
        f1_score,
        flows,
        make_pipeline,
        nn,
        np,
        plt,
        tempfile,
        torch,
        train_test_split,
    )


@app.cell
def _(plt):
    PALETTE = ["#0072B2", "#D55E00", "#009E73", "#CC79A7", "#E69F00", "#56B4E9", "#1e2a24"]
    GROUND, INK, GRID = "#ffffff", "#1e2a24", "#e2e6e4"
    plt.rcParams.update({
        "figure.facecolor": GROUND,
        "figure.constrained_layout.use": True,
        "axes.facecolor": GROUND,
        "axes.labelcolor": INK,
        "axes.grid": True,
        "axes.axisbelow": True,
        "axes.prop_cycle": plt.cycler(color=PALETTE),
        "grid.color": GRID,
        "axes.spines.top": False,
        "axes.spines.right": False,
        "legend.frameon": False,
    })


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    ## Task 1: Prepare the Data and Set Baselines

    Report the number and share of rows in each class and the number of missing values in `packets_per_s`. Explain why `flow_id` does not enter the model. Hold out 30% of the rows as a stratified split with seed 2026, then divide the held-out rows equally into validation and test rows with a second stratified split with seed 2026. Report the row count of each part. Keep the test rows aside until Task 5.

    Prepare the predictors with steps fitted on the training rows only. Fill each missing numerical value with the training median, standardize the numerical columns, and one-hot encode `protocol`, encoding an unseen category as zeros. Number the classes from 0 in alphabetical order. Store the predictors as 32-bit floating-point tensors and the class numbers as 64-bit integer tensors, and report the shape and type of both training tensors.

    Score a majority-class baseline and a logistic regression with at most 2,000 iterations, both fitted on the prepared training rows, on the validation rows. Report accuracy and macro F1 for each.
    """)


@app.cell
def _(
    ColumnTransformer,
    DummyClassifier,
    LogisticRegression,
    OneHotEncoder,
    SimpleImputer,
    StandardScaler,
    accuracy_score,
    f1_score,
    flows,
    make_pipeline,
    np,
    torch,
    train_test_split,
):
    # Write your solution here.
    counts = flows["traffic_type"].value_counts().sort_index()
    share = flows["traffic_type"].value_counts(normalize=True).sort_index()
    missing_values = flows['packets_per_s'].isna().sum()
    print(counts)
    print()
    print(share)
    print(f"Missing values in packets_per_s: {missing_values}")
    X = flows.drop(columns=["flow_id","traffic_type"])
    Y = flows['traffic_type']

    classes_sorted = sorted(flows['traffic_type'].unique())
    label_to_idx = {label:idx for idx,label in enumerate(classes_sorted)}
    y = flows['traffic_type'].map(label_to_idx).to_numpy(dtype=np.int64)
    print(label_to_idx)

    X_train_raw, X_temp_raw, y_train_np, y_temp_np = train_test_split(
        X, y, test_size=0.30, stratify=y, random_state=2026
    )

    X_val_raw, X_test_raw, y_val_np, y_test_np = train_test_split(
        X_temp_raw, y_temp_np, test_size=0.50, stratify=y_temp_np, random_state=2026
    )
    print()
    print(len(X_train_raw) , len(X_val_raw),len(X_test_raw))

    cat_cols = ["protocol"]
    num_cols = [col for col in X_train_raw.columns if col not in cat_cols]

    num_pipeline = make_pipeline(
        SimpleImputer(strategy="median"),
        StandardScaler(),
    )

    preprocessor = ColumnTransformer([
        ("num",num_pipeline,num_cols),
        ("cat",OneHotEncoder(handle_unknown="ignore",sparse_output=False),cat_cols),
    ])


    X_train_np = preprocessor.fit_transform(X_train_raw)
    X_val_np = preprocessor.transform(X_val_raw)
    X_test_np = preprocessor.transform(X_test_raw)  # се чува на страна до Task 5

    # 5. Конверзија во PyTorch тензори
    X_train_t = torch.tensor(X_train_np, dtype=torch.float32)
    y_train_t = torch.tensor(y_train_np, dtype=torch.int64)

    X_val_t = torch.tensor(X_val_np, dtype=torch.float32)
    y_val_t = torch.tensor(y_val_np, dtype=torch.int64)

    X_test_t = torch.tensor(X_test_np, dtype=torch.float32)
    y_test_t = torch.tensor(y_test_np, dtype=torch.int64)

    dummy = DummyClassifier(strategy="most_frequent").fit(X_train_np,y_train_np)
    y_val_dummy = dummy.predict(X_val_np)

    dumm_acc = accuracy_score(y_val_np,y_val_dummy)
    dummy_f1 = f1_score(y_val_np,y_val_dummy,average='macro',zero_division=0)


    logreg = LogisticRegression(max_iter=2000,random_state=2026).fit(X_train_np,y_train_np)
    log_acc = accuracy_score(y_val_np,logreg.predict(X_val_np))
    log_f1 = f1_score(y_val_np,logreg.predict(X_val_np),average = 'macro',zero_division = 0)

    print(f"Dummy acc {dumm_acc} f1 {dummy_f1}")
    print(f"LogReg acc {log_acc} f1 {log_f1}")

    return (
        X_test_np,
        X_test_t,
        X_train_t,
        X_val_t,
        classes_sorted,
        dummy,
        logreg,
        y_test_np,
        y_train_np,
        y_train_t,
        y_val_t,
    )


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    ## Task 2: Write the Training Loop and Train a Network

    ### 2.1 Batches and the Network

    Write a dataset class that returns one row of predictors and its class number by index. Build a training loader that draws batches of 64 rows shuffled by its own generator seeded with 2026, and a validation loader that reads batches of 256 rows in order.

    Define the network as a module with two hidden layers of 64 and 32 units, each followed by ReLU, and an output layer with one raw score per class. Seed PyTorch with 2026 immediately before creating the network, and report its number of trainable parameters.
    """)


@app.cell
def _(
    DataLoader,
    Dataset,
    X_train_t,
    X_val_t,
    classes_sorted,
    nn,
    torch,
    y_train_t,
    y_val_t,
):
    class FlowDataset(Dataset):
        def __init__(self, X: torch.Tensor, y: torch.Tensor):
            self.X = X
            self.y = y

        def __len__(self) -> int:
            return len(self.X)

        def __getitem__(self, idx: int):
            return self.X[idx], self.y[idx]


    train_dataset = FlowDataset(X_train_t, y_train_t)
    val_dataset = FlowDataset(X_val_t, y_val_t)

    train_generator = torch.Generator().manual_seed(2026)

    train_loader = DataLoader(
        train_dataset,
        batch_size=64,
        shuffle=True,
        generator=train_generator,
    )

    val_loader = DataLoader(
        val_dataset,
        batch_size=256,
        shuffle=False,
    )


    class FlowClassifier(nn.Module):
        def __init__(self, in_features: int, num_classes: int):
            super().__init__()
            self.net = nn.Sequential(
                nn.Linear(in_features, 64),
                nn.ReLU(),
                nn.Linear(64, 32),
                nn.ReLU(),
                nn.Linear(32, num_classes),
            )

        def forward(self, x: torch.Tensor) -> torch.Tensor:
            return self.net(x)


    in_features = X_train_t.shape[1]
    num_classes = len(classes_sorted)

    torch.manual_seed(2026)
    model = FlowClassifier(in_features, num_classes)

    trainable_params = sum(p.numel() for p in model.parameters() if p.requires_grad)
    print(f"Input features: {in_features}, Num classes: {num_classes}")
    print(f"Trainable parameters: {trainable_params}")
    return (
        FlowClassifier,
        FlowDataset,
        in_features,
        num_classes,
        train_dataset,
        val_loader,
    )


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    ### 2.2 Train With Early Stopping

    Write the training loop by hand. For each batch, compute the forward pass and the loss, clear the gradients, run the backward pass, and take an optimizer step. Evaluate in evaluation mode without recording gradients, and average every loss over rows rather than over batches.

    Train the network from Task 2.1 with cross-entropy loss and Adam with learning rate 0.001 for at most 150 epochs. Create the training loader once and reuse it in every epoch. After each epoch, compute the loss and accuracy over all training rows and over all validation rows. Stop when the validation loss has not improved by more than 0.0001 for 15 consecutive epochs, and restore the weights from the epoch with the lowest validation loss.

    Report the restored epoch, the number of epochs trained, and the validation loss, accuracy, and macro F1 of the restored network. Plot the training and validation curves of the loss and of the accuracy.
    """)


@app.cell
def _(
    DataLoader,
    FlowClassifier,
    copy,
    f1_score,
    in_features,
    nn,
    num_classes,
    plt,
    torch,
    train_dataset,
    val_loader,
):
    trained_model = FlowClassifier(in_features, num_classes)
    _train_generator = torch.Generator().manual_seed(2026)
    _train_loader = DataLoader(
        train_dataset,
        batch_size=64,
        shuffle=True,
        generator=_train_generator,
    )
    _train_eval_loader = DataLoader(
        train_dataset,
        batch_size=256,
        shuffle=False,
    )

    criterion = nn.CrossEntropyLoss()
    optimizer = torch.optim.Adam(trained_model.parameters(), lr=0.001)

    max_epochs = 150
    patience = 15
    min_delta = 0.0001


    def evaluate(m, loader, criterion, device="cpu"):
        m.eval()
        total_loss = 0.0
        total_correct = 0
        total_rows = 0
        all_preds = []
        all_targets = []

        with torch.inference_mode():
            for X_batch, y_batch in loader:
                X_batch = X_batch.to(device)
                y_batch = y_batch.to(device)

                logits = m(X_batch)
                loss = criterion(logits, y_batch)

                batch_size = y_batch.size(0)
                total_loss += loss.item() * batch_size
                preds = logits.argmax(dim=1)
                total_correct += (preds == y_batch).sum().item()
                total_rows += batch_size

                all_preds.append(preds.cpu())
                all_targets.append(y_batch.cpu())

        avg_loss = total_loss / total_rows
        acc = total_correct / total_rows
        all_preds = torch.cat(all_preds).numpy()
        all_targets = torch.cat(all_targets).numpy()
        macro_f1 = f1_score(all_targets, all_preds, average="macro", zero_division=0)
        return avg_loss, acc, macro_f1


    history = {
        "train_loss": [],
        "val_loss": [],
        "train_acc": [],
        "val_acc": [],
    }

    best_val_loss = float("inf")
    best_epoch = 0
    best_state_dict = None
    epochs_without_improvement = 0
    epochs_trained = 0

    for epoch in range(1, max_epochs + 1):
        trained_model.train()
        for X_batch, y_batch in _train_loader:
            X_batch = X_batch.to("cpu")
            y_batch = y_batch.to("cpu")

            logits = trained_model(X_batch)
            loss = criterion(logits, y_batch)

            optimizer.zero_grad()
            loss.backward()
            optimizer.step()

        train_loss, train_acc, _ = evaluate(
            trained_model, _train_eval_loader, criterion, "cpu"
        )
        val_loss, val_acc, _ = evaluate(
            trained_model, val_loader, criterion, "cpu"
        )

        history["train_loss"].append(train_loss)
        history["val_loss"].append(val_loss)
        history["train_acc"].append(train_acc)
        history["val_acc"].append(val_acc)
        epochs_trained = epoch

        if val_loss < best_val_loss - min_delta:
            best_val_loss = val_loss
            best_epoch = epoch
            best_state_dict = copy.deepcopy(trained_model.state_dict())
            epochs_without_improvement = 0
        else:
            epochs_without_improvement += 1

        if epochs_without_improvement >= patience:
            print(
                f"Early stopping на епоха {epoch} (нема подобрување > {min_delta} за {patience} епохи)."
            )
            break

    trained_model.load_state_dict(best_state_dict)
    restored_val_loss, restored_val_acc, restored_val_f1 = evaluate(
        trained_model, val_loader, criterion, "cpu"
    )

    print("\n=== Резултати од вратениот модел ===")
    print(f"Restored epoch : {best_epoch}")
    print(f"Epochs trained : {epochs_trained}")
    print(f"Val Loss       : {restored_val_loss:.4f}")
    print(f"Val Accuracy   : {restored_val_acc:.4f}")
    print(f"Val Macro F1   : {restored_val_f1:.4f}")

    epochs_range = range(1, epochs_trained + 1)
    fig, axes = plt.subplots(1, 2, figsize=(12, 4.5))

    axes[0].plot(epochs_range, history["train_loss"], label="Train Loss")
    axes[0].plot(epochs_range, history["val_loss"], label="Val Loss")
    axes[0].axvline(best_epoch, color="gray", linestyle="--", label=f"Best Epoch ({best_epoch})")
    axes[0].set_title("Loss per Epoch")
    axes[0].set_xlabel("Epoch")
    axes[0].set_ylabel("Cross-Entropy Loss")
    axes[0].legend()
    axes[0].grid(True, alpha=0.3)

    axes[1].plot(epochs_range, history["train_acc"], label="Train Accuracy")
    axes[1].plot(epochs_range, history["val_acc"], label="Val Accuracy")
    axes[1].axvline(best_epoch, color="gray", linestyle="--", label=f"Best Epoch ({best_epoch})")
    axes[1].set_title("Accuracy per Epoch")
    axes[1].set_xlabel("Epoch")
    axes[1].set_ylabel("Accuracy")
    axes[1].legend()
    axes[1].grid(True, alpha=0.3)

    plt.tight_layout()
    plt.show()
    return evaluate, trained_model


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    ## Task 3: Compare Optimizers

    Train the network from Task 2 three times: with SGD with learning rate 0.03 and momentum 0.9, with Adam with learning rate 0.001, and with AdamW with learning rate 0.001 and weight decay 0.01. Seed PyTorch with 2026 immediately before creating each network, so that every run starts from the same weights, and give every run a new training loader built as in Task 2, so that every run sees the same batches. Train each run for 40 epochs without early stopping. Report the lowest validation loss of each run and the epoch at which it occurs, and plot the training and validation loss curves of the runs together. Explain what each optimizer adds to a plain gradient step.
    """)


@app.cell
def _(
    DataLoader,
    FlowClassifier,
    evaluate,
    in_features,
    nn,
    num_classes,
    plt,
    torch,
    train_dataset,
    val_loader,
):
    opt_configs = {
        "SGD (lr=0.03, momentum=0.9)": lambda params: torch.optim.SGD(
            params, lr=0.03, momentum=0.9
        ),
        "Adam (lr=0.001)": lambda params: torch.optim.Adam(
            params, lr=0.001
        ),
        "AdamW (lr=0.001, wd=0.01)": lambda params: torch.optim.AdamW(
            params, lr=0.001, weight_decay=0.01
        ),
    }

    opt_criterion = nn.CrossEntropyLoss()
    opt_epochs = 40
    opt_results = {}

    for _name, _make_opt in opt_configs.items():
        # Исти почетни тежини за секој run
        torch.manual_seed(2026)
        _net = FlowClassifier(in_features, num_classes).to("cpu")

        # Нов training loader со ист seed за секој run да ги гледа истите batches
        _gen = torch.Generator().manual_seed(2026)
        _loader = DataLoader(
            train_dataset,
            batch_size=64,
            shuffle=True,
            generator=_gen,
        )
        # Посебен loader без shuffle за евалуација на тренинг сетот
        _eval_loader = DataLoader(
            train_dataset,
            batch_size=256,
            shuffle=False,
        )

        _opt = _make_opt(_net.parameters())

        _train_losses = []
        _val_losses = []
        _best_val = float("inf")
        _best_ep = 0

        for _epoch in range(1, opt_epochs + 1):
            _net.train()
            for _X_b, _y_b in _loader:
                _logits = _net(_X_b)
                _loss = opt_criterion(_logits, _y_b)

                _opt.zero_grad()
                _loss.backward()
                _opt.step()

            _tr_loss, _, _ = evaluate(_net, _eval_loader, opt_criterion, "cpu")
            _va_loss, _, _ = evaluate(_net, val_loader, opt_criterion, "cpu")

            _train_losses.append(_tr_loss)
            _val_losses.append(_va_loss)

            if _va_loss < _best_val:
                _best_val = _va_loss
                _best_ep = _epoch

        opt_results[_name] = {
            "train_loss": _train_losses,
            "val_loss": _val_losses,
            "best_val_loss": _best_val,
            "best_epoch": _best_ep,
        }
        print(f"{_name:30s} | Lowest Val Loss: {_best_val:.4f} (epoch {_best_ep})")

    # Заеднички графици за Train и Validation Loss
    _ep_range = range(1, opt_epochs + 1)
    _fig, _axes = plt.subplots(1, 2, figsize=(13, 5))

    for _name, _res in opt_results.items():
        _axes[0].plot(_ep_range, _res["train_loss"], label=_name)
        _axes[1].plot(_ep_range, _res["val_loss"], label=_name)

    _axes[0].set_title("Training Loss by Optimizer")
    _axes[0].set_xlabel("Epoch")
    _axes[0].set_ylabel("Cross-Entropy Loss")
    _axes[0].legend()
    _axes[0].grid(True, alpha=0.3)

    _axes[1].set_title("Validation Loss by Optimizer")
    _axes[1].set_xlabel("Epoch")
    _axes[1].set_ylabel("Cross-Entropy Loss")
    _axes[1].legend()
    _axes[1].grid(True, alpha=0.3)

    plt.tight_layout()
    plt.show()


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    ## Task 4: Diagnose Capacity and Regularize

    Train three more networks, seeding PyTorch with 2026 immediately before creating each one and giving each a new training loader with batches of 64 rows shuffled as in Task 2. Train none of them with early stopping.

    - The small network has one hidden layer of 2 units with ReLU. Train it on all training rows with Adam with learning rate 0.01 for 100 epochs.
    - The large network has two hidden layers of 128 units, each followed by ReLU. Draw a stratified subset of 300 training rows with seed 2026 from the positions of the training rows, and train the network on that subset with Adam with learning rate 0.003 for 200 epochs.
    - The regularized network is the large network with dropout with probability 0.5 after each hidden ReLU. Train it on the same subset with AdamW with learning rate 0.003 and weight decay 0.1 for 200 epochs.

    Compute each training loss over the rows that network trains on, and each validation loss over all validation rows. For each network, report the final training loss, the final validation loss, and the lowest validation loss with its epoch. Plot the three pairs of curves and diagnose each network.
    """)


@app.cell
def _(
    DataLoader,
    FlowDataset,
    X_train_t,
    evaluate,
    in_features,
    nn,
    np,
    num_classes,
    plt,
    torch,
    train_dataset,
    train_test_split,
    val_loader,
    y_train_np,
    y_train_t,
):
    # Write your solu# Stratified subset од 300 позиции од training rows (seed = 2026)
    _train_positions = np.arange(len(y_train_np))
    _sub_pos, _ = train_test_split(
        _train_positions,
        train_size=300,
        stratify=y_train_np,
        random_state=2026,
    )
    _sub_dataset = FlowDataset(X_train_t[_sub_pos], y_train_t[_sub_pos])

    # Конфигурација на трите мрежи
    _cap_configs = [
        {
            "name": "Small (2 units)",
            "net_fn": lambda: nn.Sequential(
                nn.Linear(in_features, 2),
                nn.ReLU(),
                nn.Linear(2, num_classes),
            ),
            "dataset": train_dataset,
            "opt_fn": lambda params: torch.optim.Adam(params, lr=0.01),
            "epochs": 100,
        },
        {
            "name": "Large (128-128, 300 rows)",
            "net_fn": lambda: nn.Sequential(
                nn.Linear(in_features, 128),
                nn.ReLU(),
                nn.Linear(128, 128),
                nn.ReLU(),
                nn.Linear(128, num_classes),
            ),
            "dataset": _sub_dataset,
            "opt_fn": lambda params: torch.optim.Adam(params, lr=0.003),
            "epochs": 200,
        },
        {
            "name": "Regularized (128-128 + Dropout 0.5, AdamW)",
            "net_fn": lambda: nn.Sequential(
                nn.Linear(in_features, 128),
                nn.ReLU(),
                nn.Dropout(0.5),
                nn.Linear(128, 128),
                nn.ReLU(),
                nn.Dropout(0.5),
                nn.Linear(128, num_classes),
            ),
            "dataset": _sub_dataset,
            "opt_fn": lambda params: torch.optim.AdamW(
                params, lr=0.003, weight_decay=0.1
            ),
            "epochs": 200,
        },
    ]

    _cap_criterion = nn.CrossEntropyLoss()
    cap_results = {}

    for _cfg in _cap_configs:
        _name = _cfg["name"]
        _ds = _cfg["dataset"]
        _epochs = _cfg["epochs"]

        # Seed веднаш пред креирање на секоја мрежа
        torch.manual_seed(2026)
        _net = _cfg["net_fn"]().to("cpu")

        # Нов training loader со ист seed за мешање (shuffle)
        _gen = torch.Generator().manual_seed(2026)
        _loader = DataLoader(
            _ds,
            batch_size=64,
            shuffle=True,
            generator=_gen,
        )
        # Посебен loader без shuffle за пресметка на тренинг loss врз истите редови
        _eval_loader = DataLoader(
            _ds,
            batch_size=256,
            shuffle=False,
        )

        _opt = _cfg["opt_fn"](_net.parameters())

        _train_losses = []
        _val_losses = []
        _best_val = float("inf")
        _best_ep = 0

        for _epoch in range(1, _epochs + 1):
            _net.train()
            for _X_b, _y_b in _loader:
                _logits = _net(_X_b)
                _loss = _cap_criterion(_logits, _y_b)

                _opt.zero_grad()
                _loss.backward()
                _opt.step()

            # Евалуација во eval() режим (Dropout е исклучен!)
            _tr_loss, _, _ = evaluate(_net, _eval_loader, _cap_criterion, "cpu")
            _va_loss, _, _ = evaluate(_net, val_loader, _cap_criterion, "cpu")

            _train_losses.append(_tr_loss)
            _val_losses.append(_va_loss)

            if _va_loss < _best_val:
                _best_val = _va_loss
                _best_ep = _epoch

        cap_results[_name] = {
            "train_loss": _train_losses,
            "val_loss": _val_losses,
            "final_train_loss": _train_losses[-1],
            "final_val_loss": _val_losses[-1],
            "best_val_loss": _best_val,
            "best_epoch": _best_ep,
            "epochs": _epochs,
        }

        print(
            f"{_name:44s} | "
            f"Final Train: {_train_losses[-1]:.4f} | "
            f"Final Val: {_val_losses[-1]:.4f} | "
            f"Best Val: {_best_val:.4f} (ep {_best_ep})"
        )

    # График со трите пара криви (по еден subplot за секоја мрежа)
    _fig, _axes = plt.subplots(1, 3, figsize=(16, 4.5))

    for _ax, (_name, _res) in zip(_axes, cap_results.items()):
        _ep_range = range(1, _res["epochs"] + 1)
        _ax.plot(_ep_range, _res["train_loss"], label="Train Loss")
        _ax.plot(_ep_range, _res["val_loss"], label="Val Loss")
        _ax.axvline(
            _res["best_epoch"],
            color="gray",
            linestyle="--",
            label=f"Best ({_res['best_epoch']})",
        )
        _ax.set_title(_name)
        _ax.set_xlabel("Epoch")
        _ax.set_ylabel("Cross-Entropy Loss")
        _ax.legend()
        _ax.grid(True, alpha=0.3)

    plt.tight_layout()
    plt.show()


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    ## Task 5: Save the Weights and Evaluate on the Test Rows

    Save the weights of the network from Task 2 to a file in a temporary directory, load them into a newly created network of the same architecture, and confirm that both networks give identical raw scores on the validation rows. State what else a file would have to hold to resume training rather than only to predict.

    Then score the majority baseline, the logistic regression, and the restored network once on the test rows, reporting accuracy and macro F1 for each. Show the confusion matrix of the network with each row normalized by the true class. Report the recall of the rarest class and the class it is most often mistaken for. Finally, convert the network's raw scores for the first test row into class probabilities and report them.
    """)


@app.cell
def _(
    FlowClassifier,
    X_test_np,
    X_test_t,
    X_val_t,
    classes_sorted,
    dummy,
    in_features,
    logreg,
    np,
    num_classes,
    plt,
    tempfile,
    torch,
    trained_model,
    y_test_np,
):
    # Write your solution here.import tempfile
    from pathlib import Path
    from sklearn.metrics import ConfusionMatrixDisplay, accuracy_score, confusion_matrix, f1_score

    # 1. Зачувување и вчитување на тежините од Task 2 (trained_model) во временски директориум
    with tempfile.TemporaryDirectory() as _tmp_dir:
        _weights_path = Path(_tmp_dir) / "flow_classifier_weights.pt"
        torch.save(trained_model.state_dict(), _weights_path)

        _reloaded_net = FlowClassifier(in_features, num_classes).to("cpu")
        _reloaded_net.load_state_dict(
            torch.load(_weights_path, map_location="cpu", weights_only=True)
        )

    # Проверка дека двете мрежи даваат идентични raw scores (logits) на validation редовите
    trained_model.eval()
    _reloaded_net.eval()

    with torch.inference_mode():
        _orig_val_logits = trained_model(X_val_t)
        _reloaded_val_logits = _reloaded_net(X_val_t)

    _identical_logits = torch.equal(_orig_val_logits, _reloaded_val_logits)
    print(f"Identical raw scores on validation rows: {_identical_logits}")

    # 2. Евалуација на TEST сетот (еднаш)
    _dummy_test_preds = dummy.predict(X_test_np)
    _logreg_test_preds = logreg.predict(X_test_np)

    with torch.inference_mode():
        _test_logits = _reloaded_net(X_test_t)
        _nn_test_preds = _test_logits.argmax(dim=1).numpy()

    _test_scores = [
        ("Majority baseline", _dummy_test_preds),
        ("Logistic Regression", _logreg_test_preds),
        ("Restored Network (MLP)", _nn_test_preds),
    ]

    print("\n=== Test Set Results ===")
    for _label, _preds in _test_scores:
        _acc = accuracy_score(y_test_np, _preds)
        _f1 = f1_score(y_test_np, _preds, average="macro", zero_division=0)
        print(f"{_label:24s} | Accuracy: {_acc:.4f} | Macro F1: {_f1:.4f}")

    # 3. Confusion Matrix (нормализирана по редови / true class)
    _cm_norm = confusion_matrix(
        y_test_np, _nn_test_preds, labels=range(num_classes), normalize="true"
    )
    _cm_raw = confusion_matrix(
        y_test_np, _nn_test_preds, labels=range(num_classes)
    )

    _fig, _ax = plt.subplots(figsize=(7, 6))
    _disp = ConfusionMatrixDisplay(
        confusion_matrix=_cm_norm, display_labels=classes_sorted
    )
    _disp.plot(ax=_ax, cmap="Blues", values_format=".2f", colorbar=True)
    _ax.set_title("Normalized Confusion Matrix (Restored MLP on Test Set)")
    plt.tight_layout()
    plt.show()

    # 4. Recall на најретката класа и со која класа најчесто се меша
    _test_counts = np.bincount(y_test_np, minlength=num_classes)
    _rarest_idx = int(np.argmin(_test_counts))
    _rarest_name = classes_sorted[_rarest_idx]
    _rarest_recall = _cm_norm[_rarest_idx, _rarest_idx]

    _mistake_row = _cm_raw[_rarest_idx].copy()
    _mistake_row[_rarest_idx] = -1  # ја исклучуваме точната класа
    _most_confused_idx = int(np.argmax(_mistake_row))
    _most_confused_count = int(_cm_raw[_rarest_idx, _most_confused_idx])
    _most_confused_name = classes_sorted[_most_confused_idx]

    print(f"\nRarest class in test set: '{_rarest_name}' (n={_test_counts[_rarest_idx]})")
    print(f"Recall of '{_rarest_name}': {_rarest_recall:.4f}")
    if _most_confused_count > 0:
        print(
            f"Most often mistaken for: '{_most_confused_name}' "
            f"({_most_confused_count} rows, {_cm_norm[_rarest_idx, _most_confused_idx]:.2%})"
        )
    else:
        print(f"No misclassifications for '{_rarest_name}' on the test set.")

    # 5. Raw scores (logits) -> класи на веројатности за првиот test ред
    _first_logits = _test_logits[0]
    _first_probs = torch.softmax(_first_logits, dim=0)

    print("\n=== First Test Row Probabilities ===")
    print(f"True class: '{classes_sorted[y_test_np[0]]}'")
    for _cls_name, _logit, _prob in zip(
        classes_sorted, _first_logits.tolist(), _first_probs.tolist()
    ):
        print(f"  {_cls_name:20s} | logit: {_logit:8.4f} | prob: {_prob:.4f}")
    return accuracy_score, f1_score


if __name__ == "__main__":
    app.run()
