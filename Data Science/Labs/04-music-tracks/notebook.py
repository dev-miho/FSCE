import marimo

__generated_with = "0.26.1"
app = marimo.App(
    width="full",
    css_file="/home/devmiho/FSCE/Data Science/gemini-code-1797787138749.css",
)


@app.cell
def _():
    import marimo as mo

    return (mo,)


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    # Laboratory Exercise 4: Music Tracks

    A streaming service wants to suggest a genre for uploaded tracks from audio descriptors, so that its editors start from a sensible label. Each row is one synthetic track, and the class is rock, electronic, jazz, or classical. The classes are not equally common, and none of the measurements separates them on its own.

    The file `data/tracks.csv` contains the following columns.

    | Column | Meaning |
    | --- | --- |
    | `track_id` | This identifier distinguishes tracks. Exclude it from the predictors. |
    | `tempo_bpm` | This is the estimated tempo in beats per minute. |
    | `loudness_db` | This is the mean loudness in decibels relative to full scale. |
    | `spectral_centroid_hz` | This is the centre of mass of the spectrum in hertz. A blank cell means the analysis did not finish. |
    | `dynamic_range_db` | This is the difference between loud and quiet passages in decibels. |
    | `vocal_share` | This is the share of the track in which a voice is detected. |
    | `duration_s` | This is the duration of the track in seconds. |
    | `energy` | This is a perceptual energy score between 0 and 1. |
    | `track_number` | This is the position of the track on its release. |
    | `release_format` | The track was released on an album, as a single, or on a compilation. |
    | `genre` | This is the class to predict. |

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
    tracks = pd.read_csv(DATA / "tracks.csv")
    tracks.head()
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
        make_pipeline,
        nn,
        pd,
        plt,
        torch,
        tracks,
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

    Report the number and share of rows in each class and the number of missing values in `spectral_centroid_hz`. Explain why `track_id` does not enter the model. Hold out 30% of the rows as a stratified split with seed 2026, then divide the held-out rows equally into validation and test rows with a second stratified split with seed 2026. Report the row count of each part. Keep the test rows aside until Task 5.

    Prepare the predictors with steps fitted on the training rows only. Fill each missing numerical value with the training median, standardize the numerical columns, and one-hot encode `release_format`, encoding an unseen category as zeros. Number the classes from 0 in alphabetical order. Store the predictors as 32-bit floating-point tensors and the class numbers as 64-bit integer tensors, and report the shape and type of both training tensors.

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
    make_pipeline,
    pd,
    torch,
    tracks,
    train_test_split,
):
    # Write your solution here.
    count = tracks['genre'].value_counts().sort_index()
    share = tracks['genre'].value_counts(normalize=True).sort_index()
    empty = tracks['spectral_centroid_hz'].isna().sum()
    print(empty)
    summary = pd.DataFrame({'count':count, 'share':share})
    print(summary)
    print(f"\n track_id does not enter the model because it is unique feature for each row ,and doesn't give any information for the prediction.Also it can cause overfitting/memorization")

    X = tracks.drop(columns=['track_id','genre'])
    Y = tracks['genre']

    x_train,x_tmp,y_train,y_tmp = train_test_split(X,Y,test_size=0.3,stratify=Y,random_state=2026)

    x_val,x_test,y_val,y_test = train_test_split(x_tmp,y_tmp,test_size=0.5,stratify=y_tmp,random_state=2026)

    print(f"Train size {len(x_train)} Val size {len(x_val)} Test size {len(x_test)}")


    num_cols = [col for col in x_train.columns if col != 'release_format']

    classes = sorted(tracks['genre'].dropna().unique())
    print(classes)
    label_to_id = {label : i for i ,label in enumerate(classes)}


    num_pipe = make_pipeline(
        SimpleImputer(strategy='median'),
        StandardScaler()
    )


    preprocess = ColumnTransformer([
        ('num', num_pipe, num_cols),
        ('cat', OneHotEncoder(handle_unknown='ignore', sparse_output=False),['release_format'])
    ])
    x_train_preprocess = preprocess.fit_transform(x_train)
    x_val_preprocess = preprocess.transform(x_val)
    x_test_preprocess = preprocess.transform(x_test)

    x_train_tensor = torch.tensor(x_train_preprocess, dtype=torch.float32)
    x_val_tensor = torch.tensor(x_val_preprocess,dtype=torch.float32)
    x_test_tensor = torch.tensor(x_test_preprocess, dtype=torch.float32)

    y_train_tensor = torch.tensor(y_train.map(label_to_id).to_numpy(),dtype = torch.long)
    y_val_tensor = torch.tensor(y_val.map(label_to_id).to_numpy(),dtype=torch.long)
    y_test_tensor = torch.tensor(y_test.map(label_to_id).to_numpy(),dtype=torch.long)
    print(f"\nx_train_tensor: shape={x_train_tensor.shape}, dtype={x_train_tensor.dtype}")
    print(f"y_train_tensor: shape={y_train_tensor.shape}, dtype={y_train_tensor.dtype}")



    models ={
        "Majority-class baseline":DummyClassifier(strategy='most_frequent'),
        "Logistic Regression" : LogisticRegression(max_iter=2000 ,random_state=2026)
    }
    print()
    for name,model in models.items():
        model.fit(x_train_preprocess,y_train)
        val_preds = model.predict(x_val_preprocess)

        acc = accuracy_score(y_val,val_preds)
        macro_f1 = f1_score(y_val,val_preds,average='macro')
        print(f"{name}: Accuracy = {acc} Macro F1 = {macro_f1}")
    return (
        classes,
        model,
        x_train_tensor,
        x_val_tensor,
        y_train_tensor,
        y_val_tensor,
    )


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    ## Task 2: Write the Training Loop and Train a Network

    ### 2.1 Batches and the Network

    Write a dataset class that returns one row of predictors and its class number by index. Build a training loader that draws batches of 64 rows shuffled by its own generator seeded with 2026, and a validation loader that reads batches of 256 rows in order.

    Define the network as a module with two hidden layers of 32 and 32 units, each followed by ReLU, and an output layer with one raw score per class. Seed PyTorch with 2026 immediately before creating the network, and report its number of trainable parameters.
    """)


@app.cell
def _(
    DataLoader,
    Dataset,
    classes,
    nn,
    torch,
    x_train_tensor,
    x_val_tensor,
    y_train_tensor,
    y_val_tensor,
):
    # Write your solution here.

    class TracksDataset(Dataset):
        def __init__(self, X: torch.Tensor, Y: torch.Tensor):
            self.X = X
            self.Y = Y

        def __len__(self):
            return len(self.X)

        def __getitem__(self, idx):
            return self.X[idx], self.Y[idx]

    gen = torch.Generator().manual_seed(2026)

    train_loader = DataLoader(TracksDataset(x_train_tensor,y_train_tensor),batch_size=64,shuffle=True,generator=gen)
    val_loader = DataLoader(TracksDataset(x_val_tensor,y_val_tensor),batch_size=256,shuffle=False)

    class TrackModel(nn.Module):
        def __init__(self,in_features,num_classes):
            super().__init__()
            self.net = nn.Sequential(
                nn.Linear(in_features,32),
                nn.ReLU(),
                nn.Linear(32,32),
                nn.ReLU(),
                nn.Linear(32,num_classes),
            )
        def forward(self,x:torch.Tensor) -> torch.Tensor:
            return self.net(x)

    torch.manual_seed(2026)
    in_features = x_train_tensor.shape[1]
    num_classes = len(classes)

    track1_model = TrackModel(in_features,num_classes)
    trainable_params = sum(p.numel() for p in track1_model.parameters() if p.requires_grad)
    print(f"Trainable parameters: {trainable_params}")
    return TrackModel, TracksDataset, val_loader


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
    TrackModel,
    TracksDataset,
    classes,
    copy,
    f1_score,
    nn,
    plt,
    torch,
    val_loader,
    x_train_tensor,
    y_train_tensor,
):
    # Write your solution here.
    train_dataset = TracksDataset(x_train_tensor, y_train_tensor)
    _train_gen = torch.Generator().manual_seed(2026)
    _train_loader = DataLoader(
        train_dataset, batch_size=64, shuffle=True, generator=_train_gen
    )
    _train_eval_loader = DataLoader(train_dataset, batch_size=256, shuffle=False)

    torch.manual_seed(2026)
    track_model = TrackModel(in_features=x_train_tensor.shape[1], num_classes=len(classes))

    criterion = nn.CrossEntropyLoss()
    optimizer = torch.optim.Adam(track_model.parameters(), lr=0.001)
    max_epochs = 150

    best_val_loss = float("inf")
    best_epoch = 0
    best_weights = copy.deepcopy(track_model.state_dict())

    epochs_without_improvement = 0

    def evaluate(model : nn.Module,loader :DataLoader,criterion : nn.Module):
        model.eval()
        total_loss = 0.0
        total_correct = 0
        total_rows = 0
        all_preds = []
        all_targets = []

        with torch.inference_mode():
            for x_batch,y_batch in loader:
                logits = model(x_batch)
                loss = criterion(logits,y_batch)
                batch_size = x_batch.size(0)
                total_loss += loss.item() * batch_size
                preds = logits.argmax(dim = 1)
                total_correct += (preds == y_batch).sum().item()
                total_rows += batch_size

                all_preds.append(preds)
                all_targets.append(y_batch)

        avg_loss = total_loss/total_rows

        acc = total_correct/total_rows

        return avg_loss,acc,torch.cat(all_preds),torch.cat(all_targets)

    min_delta = 0.0001
    patience = 15
    history = {
        "train_loss":[],
        "val_loss":[],
        "train_acc":[],
        "val_acc":[],
    }
    for epoch in range(1, max_epochs + 1):
        track_model.train()
        for x_batch, y_batch in _train_loader:
            logits = track_model(x_batch)
            loss = criterion(logits, y_batch)

            optimizer.zero_grad()
            loss.backward()
            optimizer.step()

        train_loss, train_acc, _, _ = evaluate(track_model, _train_eval_loader, criterion)
        val_loss, val_acc, _, _ = evaluate(track_model, val_loader, criterion)

        history["train_loss"].append(train_loss)
        history["val_loss"].append(val_loss)
        history["train_acc"].append(train_acc)
        history["val_acc"].append(val_acc)

        if val_loss< best_val_loss - min_delta:
    
            best_val_loss= val_loss
            best_epoch = epoch
            epochs_without_improvement = 0
            best_weights=copy.deepcopy(track_model.state_dict())

        else:
            epochs_without_improvement+=1
        if epochs_without_improvement >= patience:
            break

    epochs_trained = len(history["train_loss"])

    track_model.load_state_dict(best_weights)

    val_loss, val_acc, val_predss, val_targets = evaluate(track_model, val_loader, criterion)
    val_macro_f1 = f1_score(val_targets.numpy(),val_predss.numpy(),average='macro')

    print(f"Restored epoch:   {best_epoch}")
    print(f"Epochs trained:   {epochs_trained}")
    print(f"Val Loss:         {val_loss:.4f}")
    print(f"Val Accuracy:     {val_acc:.4f}")
    print(f"Val Macro F1:     {val_macro_f1:.4f}")

    epochs_range = range(1, epochs_trained + 1)
    fig, (ax_loss, ax_acc) = plt.subplots(1, 2, figsize=(10, 4))

    ax_loss.plot(epochs_range, history["train_loss"], label="Train loss")
    ax_loss.plot(epochs_range, history["val_loss"], label="Validation loss")
    ax_loss.axvline(best_epoch, color="#1e2a24", linestyle="--", linewidth=1, label=f"Best epoch ({best_epoch})")
    ax_loss.set_title("Loss")
    ax_loss.set_xlabel("Epoch")
    ax_loss.set_ylabel("Cross-entropy loss")
    ax_loss.legend()

    ax_acc.plot(epochs_range, history["train_acc"], label="Train accuracy")
    ax_acc.plot(epochs_range, history["val_acc"], label="Validation accuracy")
    ax_acc.axvline(best_epoch, color="#1e2a24", linestyle="--", linewidth=1, label=f"Best epoch ({best_epoch})")
    ax_acc.set_title("Accuracy")
    ax_acc.set_xlabel("Epoch")
    ax_acc.set_ylabel("Accuracy")
    ax_acc.legend()

    fig
    return


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    ## Task 3: Compare Hidden Activations

    Train the network from Task 2 three times with Adam with learning rate 0.001, using ReLU, tanh, and sigmoid after both hidden layers. Seed PyTorch with 2026 immediately before creating each network, so that every run starts from the same weights, and give every run a new training loader built as in Task 2, so that every run sees the same batches. Train each run for 40 epochs without early stopping. Report the lowest validation loss of each run and the epoch at which it occurs, and plot the training and validation loss curves of the runs together. Explain why the activation changes how fast the network learns.
    """)


@app.cell
def _():
    # Write your solution here.
    return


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
def _():
    # Write your solution here.
    return


@app.cell(hide_code=True)
def _(mo):
    mo.md(r"""
    ## Task 5: Save the Weights and Evaluate on the Test Rows

    Save the weights of the network from Task 2 to a file in a temporary directory, load them into a newly created network of the same architecture, and confirm that both networks give identical raw scores on the validation rows. State what else a file would have to hold to resume training rather than only to predict.

    Then score the majority baseline, the logistic regression, and the restored network once on the test rows, reporting accuracy and macro F1 for each. Show the confusion matrix of the network with each row normalized by the true class. Report the recall of the rarest class and the class it is most often mistaken for. Finally, convert the network's raw scores for the first test row into class probabilities and report them.
    """)


@app.cell
def _():
    # Write your solution here.
    return


if __name__ == "__main__":
    app.run()
