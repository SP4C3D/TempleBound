import React, { useEffect, useState } from "react";
import Timer from "./Timer";

export default function StatusBar({
  username,
  gameOver,
  isTransitioning,
  money,
  updateStats,
  stats,
  inventory,
  setInventory,
}) {
  const [startTime] = useState(new Date());
  const [virtualTime, setVirtualTime] = useState(new Date(startTime));
  const [isBackpackOpen, setIsBackpackOpen] = useState(false);
  const [itemNotice, setItemNotice] = useState("");

  useEffect(() => {
    if (gameOver || isTransitioning) return;
    const interval = setInterval(() => {
      setVirtualTime((prev) => new Date(prev.getTime() + 60000));
      updateStats("food", -0.5);
      updateStats("energy", -0.3);
      updateStats("hygiene", -0.15);
      updateStats("mood", -0.2);
    }, 1000);

    return () => clearInterval(interval);
  }, [gameOver, isTransitioning]);

  useEffect(() => {
    if (!isBackpackOpen) return;
    const handleKeyDown = (e) => {
      if (e.key === "Escape") setIsBackpackOpen(false);
    };
    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [isBackpackOpen]);

  useEffect(() => {
    if (!itemNotice) return;
    const timer = setTimeout(() => setItemNotice(""), 2000);
    return () => clearTimeout(timer);
  }, [itemNotice]);

  const handleUseItem = (item) => {
    if ((inventory[item] || 0) <= 0) return;

    if (item === "fish") {
      setItemNotice("Fish can be sold at the River Post Store (+$100).");
      return;
    }

    switch (item) {
      case "apple":
        updateStats("food", 10);
        setItemNotice("Ate an Apple (+10 Food)");
        break;
      case "music":
        updateStats("mood", 15);
        setItemNotice("Listened to Music (+15 Mood)");
        break;
      case "drink":
        updateStats("energy", 20);
        setItemNotice("Drank Energy Drink (+20 Energy)");
        break;
      default:
        break;
    }

    setInventory((prev) => ({
      ...prev,
      [item]: Math.max(0, (prev[item] || 0) - 1),
    }));
  };

  const getItemCount = () =>
    Object.values(inventory).reduce((acc, val) => acc + (val || 0), 0);

  const inventoryItems = [
    {
      key: "apple",
      label: "Apple",
      effect: "+10 Food",
      img: "/assets/itemApple.png",
      count: inventory.apple || 0,
      usable: true,
    },
    {
      key: "music",
      label: "Music",
      effect: "+15 Mood",
      img: "/assets/itemMusic.png",
      count: inventory.music || 0,
      usable: true,
    },
    {
      key: "drink",
      label: "Energy Drink",
      effect: "+20 Energy",
      img: "/assets/itemDrink.png",
      count: inventory.drink || 0,
      usable: true,
    },
    {
      key: "fish",
      label: "Fish",
      effect: "Sell at Store",
      img: "/assets/itemFish.png",
      count: inventory.fish || 0,
      usable: false,
    },
  ];

  const visibleItems = inventoryItems.filter((item) => item.count > 0);

  return (
    <>
      <div className="bg-light rounded bg-opacity-75 shadow p-3 mb-3 statusbar-card">
        <Timer username={username} virtualTime={virtualTime} startTime={startTime} />

        <div className="d-flex w-100 align-items-center justify-content-between gap-2">
          <button
            type="button"
            className="btn btn-sm btn-outline-secondary d-inline-flex align-items-center gap-1 py-1 px-2"
            onClick={() => setIsBackpackOpen(true)}
          >
            <i className="bi bi-backpack3-fill"></i>
            <span>{getItemCount()} items</span>
          </button>

          <div className="text-muted small text-nowrap fw-semibold">
            <i className="fas fa-coins text-warning me-1"></i>
            <span id="money">{money}</span>
          </div>
        </div>

        <div className="row row-cols-lg-4 row-cols-2 g-2 mt-2 status-bars-row">
          <StatusBarItem icon="fas fa-utensils text-success" label="Food" value={stats.food} barId="food-bar" barColor="bg-success" />
          <StatusBarItem icon="fas fa-bed text-info" label="Energy" value={stats.energy} barId="energy-bar" barColor="bg-info" />
          <StatusBarItem icon="fas fa-star-of-life text-warning" label="Hygiene" value={stats.hygiene} barId="hygiene-bar" barColor="bg-warning" />
          <StatusBarItem icon="fas fa-smile text-primary" label="Mood" value={stats.mood} barId="mood-bar" barColor="bg-primary" />
        </div>
      </div>

      {/* React-controlled Backpack Modal */}
      {isBackpackOpen && (
        <>
          <div
            className="modal-backdrop fade show"
            style={{ zIndex: 1055 }}
            onClick={() => setIsBackpackOpen(false)}
          ></div>
          <div
            className="modal fade show d-block"
            id="backpackModal"
            tabIndex="-1"
            role="dialog"
            aria-labelledby="backpackModalLabel"
            aria-modal="true"
            style={{ zIndex: 1060 }}
            onClick={() => setIsBackpackOpen(false)}
          >
            <div
              className="modal-dialog modal-dialog-centered"
              onClick={(e) => e.stopPropagation()}
            >
              <div className="modal-content">
                <div className="modal-header">
                  <h1 className="modal-title fs-5" id="backpackModalLabel">
                    <i className="bi bi-backpack3-fill me-2"></i>Backpack Items
                  </h1>
                  <button
                    type="button"
                    className="btn-close"
                    aria-label="Close"
                    onClick={() => setIsBackpackOpen(false)}
                  ></button>
                </div>
                <div className="modal-body">
                  {itemNotice && (
                    <div className="alert alert-info py-1 px-2 small text-center mb-3">
                      {itemNotice}
                    </div>
                  )}
                  {visibleItems.length === 0 ? (
                    <p className="text-muted text-center mb-0 py-3">
                      Your backpack is empty. Collect crates, fish, or visit the River Post Store!
                    </p>
                  ) : (
                    <div className="row row-cols-2 row-cols-sm-4 g-2 justify-content-center">
                      {visibleItems.map((item) => (
                        <div className="col" key={item.key}>
                          <button
                            type="button"
                            className={`btn w-100 h-100 p-2 border rounded d-flex flex-column align-items-center justify-content-between ${
                              item.usable ? "btn-light" : "btn-outline-secondary"
                            }`}
                            onClick={() => handleUseItem(item.key)}
                          >
                            <img
                              src={item.img}
                              alt={item.label}
                              style={{ height: "48px", width: "48px", objectFit: "contain" }}
                            />
                            <div className="fw-semibold small mt-1">{item.label}</div>
                            <div className="text-muted" style={{ fontSize: "0.72rem" }}>
                              {item.effect}
                            </div>
                            <span className="badge bg-dark mt-1">x{item.count}</span>
                          </button>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              </div>
            </div>
          </div>
        </>
      )}
    </>
  );
}

function StatusBarItem({ icon, label, value, barId, barColor }) {
  return (
    <div className="col d-flex align-items-center" title={`${label}: ${Math.round(value)}%`}>
      <i className={`${icon} me-1`}></i>
      <div className="progress flex-fill border border-secondary-subtle" style={{ height: "14px" }}>
        <div
          id={barId}
          className={`progress-bar ${barColor}`}
          style={{ width: `${Math.max(0, Math.min(100, value))}%` }}
        ></div>
      </div>
    </div>
  );
}
